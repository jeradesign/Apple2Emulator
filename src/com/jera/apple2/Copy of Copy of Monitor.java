// Monitor emulator
//	-jwb 12/30/97

package com.jera.apple2;

import java.io.*;

public class Monitor
{
	private RAM theRAM;
	private RegSet theRegs;
	private RegSet saveRegs;

	private int dest;
	private int start;
	private int end;

	Instruction myInstr = new Instruction();

	private DataInputStream dis;
	
	private static final boolean DEBUG = true;

	public Monitor(RAM theRAM, RegSet theRegs)
	{
		this.theRAM = theRAM;
		this.theRegs = theRegs;
		this.saveRegs = (RegSet) this.theRegs.clone();

		dis = new DataInputStream(System.in);
	}

	public Monitor()
	{
		this(new RAM(), new RegSet());
	}

	public void command(String cmd)
	{
		this.saveRegs = (RegSet) this.theRegs.clone();
		String cmdLine = cmd;
		while (true)
		{
			try
			{
				if (cmd != null)
				{
					handleCommand(cmd);
					break;
				}
				else
				{
					System.out.print("* ");
					cmdLine = dis.readLine();
					cmdLine = cmdLine + "\n";
					handleCommand(cmdLine);
				}
			}
			catch (IOException e)
			{
				System.out.println(e);
				e.printStackTrace();
				break;
			}
			catch (EmulatorException e)
			{
				System.out.println(e);
				e.printStackTrace();
			}
		}
	}
	
	public void handleCommand(String cmd) throws EmulatorException
	{
		int state = 0;
		char c;
		int i=0;

		for (i=0; i<cmd.length(); i++)
		{
			c = Character.toLowerCase(cmd.charAt(i));
			switch (c)
			{
			case '0':
			case '1':
			case '2':
			case '3':
			case '4':
			case '5':
			case '6':
			case '7':
			case '8':
			case '9':
			case 'a':
			case 'b':
			case 'c':
			case 'd':
			case 'e':
			case 'f':
				if (state == 0 || state == 2 || state == 4)
				{
					end = 0;
					state++;
				}
				end = 16*end + Character.digit(c, 16);
				if (state < 2)
				{
					dest = end;
				}
				if (state < 4)
				{
					start = end;
				}
				break;
			case '.':
				state = 4;
				break;
			case '<':
				state = 2;
				break;
			case 'l':	// lowercase "L"
				start = end = list(end);
				state = -1; // supress dump on next character  
				break;
			case 't':
				trace();
				break;
			case 's':
				step();
				break;
			case 'g':
				go();
				break;
			case ' ':
			case '\n':
			case '\r':
				if (DEBUG)
				{
					System.out.print("dest = ");
					HexUtil.printWord(dest);
					System.out.print(", start = ");
					HexUtil.printWord(start);
					System.out.print(", end = ");
					HexUtil.printWord(end);
					System.out.println(", state = " + state);
                }
				if (state == 0)
				{
					end = (start & 0xfff8) + 7;
					start = end = showRange(start, end);
				}
				else if (state == 1)
				{
					start = end = showByte(start);
				}
				else if (state > 1)
				{
					start = end = showRange(start, end);
				}
				state = 0;
				break;
			default:
				System.out.println("BEEP!");
			}
		}
	}
	
	public int showByte(int addr) throws EmulatorException
	{
		HexUtil.printWord(addr);
		System.out.print("- ");
		HexUtil.printByte(theRAM.peek(addr));
		System.out.print(" " + theRAM.peek(addr));
		System.out.println();
		return addr + 1;
	}
	
	public int showRange(int start, int end) throws EmulatorException
	{
		start &= 0xffff;
		end &= 0xffff;
		
		boolean firstTime = true;
		int i;
		
		for (i=start; i<=end ; i++)
		{
			if ((i%8) == 0 || firstTime)
			{
				if (!firstTime)
					System.out.println();
				HexUtil.printWord(i);
				System.out.print("-");
				firstTime = false;
			}
			System.out.print(" ");
			HexUtil.printByte(theRAM.peek(i));
		}
		
		System.out.println();
		return i;
	}
	
	public int list(int addr) throws EmulatorException
	{
		Reg16 pcReg = new Reg16(addr);
		
		for (int i=0; i<20; i++)
		{
			try
			{
				myInstr.decode(theRAM, pcReg);
				myInstr.printHex();
				myInstr.printAsm();
				System.out.println();
			}
			catch (EmulatorException e)
			{
				System.out.println(e);
				e.printStackTrace();
			}
		}
		
		return pcReg.getValue();
	}
	
	public void step() throws EmulatorException
	{
		myInstr.decode(theRAM, theRegs.pcReg);
		myInstr.printHex();
		myInstr.printAsm();
		System.out.println();
		myInstr.execute(theRAM, theRegs);
		theRegs.print();
		System.out.println();
	}
	
	public void trace() throws EmulatorException
	{
		for (;;)
			step();
	}
	
	public void go() throws EmulatorException
	{
		for (;;)	// only way out is via a BRK!
		{
			myInstr.decode(theRAM, theRegs.pcReg);
			myInstr.execute(theRAM, theRegs);
		}
	}	
}