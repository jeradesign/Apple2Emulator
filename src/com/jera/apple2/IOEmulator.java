package com.jera.apple2;

import java.io.*;

public class IOEmulator
{
	public static int handleAddr(int addr, RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		if (addr >= 0xc000 && addr <= 0xc00f)
		{
			return keyboard(theRAM, theRegs);
		}
		else if (addr >= 0xc010 && addr <= 0xc01f)
		{
			return 0;
		}
		else
			return -1;
	}

	public static int keyboard(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		try
		{
			int c;
			do {				
				c = System.in.read();
			} while (c == 0x0a);
			
			if (c == 0x1b)
				throw new BreakException(Integer.toString(theRegs.pcReg.getValue()));
			System.out.println("key = " + Integer.toString(c, 16) + " - " + (char) c);
			return (c | 0x80) & 0xff;
		}
		catch (IOException e)
		{
			return -1;
		}
	}
}