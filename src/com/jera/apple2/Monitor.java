// Monitor emulator
//	-jwb 12/30/97

package com.jera.apple2;

import java.io.*;

public class Monitor
{
	private static final int hgrLineStart[] = {
		0x2000, 0x2080, 0x2100, 0x2180, 0x2200, 0x2280, 0x2300, 0x2380,
		0x2028, 0x20a8, 0x2128, 0x21a8, 0x2228, 0x22a8, 0x2328, 0x23a8,
		0x2050, 0x20d0, 0x2150, 0x21d0, 0x2250, 0x22d0, 0x2350, 0x23d0 };

	private static final int lineStart[] = {
		0x0400, 0x0480, 0x0500, 0x0580, 0x0600, 0x0680, 0x0700, 0x0780,
		0x0428, 0x04a8, 0x0528, 0x05a8, 0x0628, 0x06a8, 0x0728, 0x07a8,
		0x0450, 0x04d0, 0x0550, 0x05d0, 0x0650, 0x06d0, 0x0750, 0x07d0 };

	private RAM theRAM;
	private RegSet theRegs;
	private RegSet saveRegs;

	private int dest;
	private int start;
	private int end;
	private int value;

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
				printInstr();		
				printStatus();
				
				e.printStackTrace();
				if (cmd != null)
					break;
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
				if (state == 6)
					state = 7;
				if (state == 7)
				{
					value = 16 * value + Character.digit(c, 16);
					break;
				}
				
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
			case ':':
				state = 6;
				break;
			case 'l':	// lowercase "L"
				start = end = list(end);
				state = -1; // supress dump on next character  
				break;
			case 't':
				theRegs.pcReg.setValue(end);
				trace();
				start = end = theRegs.pcReg.getValue();
				state = -1; // supress dump on next character  
				break;
			case 's':
				theRegs.pcReg.setValue(end);
				step();
				start = end = theRegs.pcReg.getValue();
				state = -1; // supress dump on next character  
				break;
			case 'g':
				theRegs.pcReg.setValue(end);
				go();
				start = end = theRegs.pcReg.getValue();
				state = -1; // supress dump on next character  
				break;
			case 'z':
				myInstr.printCoverage();
				state = -1; // supress dump on next character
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
				else if (state == 7)
				{
					theRAM.poke(start, value);
					start++;
					value = 0;
					state = 6;
					break;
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
//		System.out.print(" " + theRAM.peek(addr));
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
			try
			{
				HexUtil.printByte(theRAM.peek(i));
			}
			catch (UnusedAddressException e)
			{
				System.out.print("??");
			}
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
		int addr = theRegs.pcReg.getValue();
		if (addr < 0xf800)
			printInstr();		
		myInstr.execute(theRAM, theRegs);
		if (addr < 0xf800)
			printStatus();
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

	private void printInstr()
	{
		myInstr.printHex();
		myInstr.printAsm();
		System.out.println();
	}
	
	private void printStatus()
	{
		theRegs.print();
//		System.out.println();

		if (true)
		{
			System.out.print(" -->");
			try
			{
				for (int i = theRegs.sReg.getValue() + 1; i<0x100; i++)
				{
					System.out.print(" ");
					HexUtil.printByte(theRAM.peek(i+0x0100));
				}
			}
			catch (EmulatorException e)
			{
				System.out.print(" err");
			}
		}
		System.out.println(" (bottom)");
    }
}