/** Apple II RAM Emulator */

package com.jera.apple2;

import java.io.*;

public class RAM
{
	public static Console theConsole;

	public static void setConsole(Console theConsole)
	{
		RAM.theConsole = theConsole;
	}

    public int bload(InputStream i) throws IOException
    {
		DataInputStream dis = new DataInputStream(i);
		int addr;
		int len;

		addr = dis.readByte() & 0xff;
		addr = addr + 256*(dis.readByte() & 0xff);
		len = dis.readByte() & 0xff;
		len = len + 256*(dis.readByte() & 0xff);

if (false) {
		System.out.print("addr = ");
		HexUtil.printWord(addr);
		System.out.println();

		System.out.print("len  = ");
		HexUtil.printWord(len);
		System.out.println();
}

		int j = 0;
		int b = 0;
		try {
			for (j = addr; j < addr + len; j++) {
				b = dis.read();
				poke(j, b);
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			throw new IOException("Error writing byte " + Integer.toHexString(b) + " to location " + Integer.toHexString(j));
		}
//		dis.readFully(memory, addr, len);
//		for (int j = addr; len>0; j++)
//		{
//			used[j] = true;
//			len--;
//		}

		return addr;
    }

    public int bload(File f) throws IOException
    {
    	FileInputStream fis = new FileInputStream(f);

    	return this.bload(fis);
    }

    public int bload(String s) throws IOException
    {
    	File f = new File(s);

    	return this.bload(f);
    }

	byte memory[] = new byte[0x10000];
	boolean used[] = new boolean[0x10000];

	public RAM()
	{
	}

	public int peek(int addr) throws UnusedAddressException, BadAddressException
	{
		if (addr < 0 || addr > 0xffff)
			throw new BadAddressException(Integer.toString(addr, 16));

		if ((addr >= 0xc000 && addr <= 0xc01f) || (addr >= 0xc050 && addr <= 0xc05f))
			return theConsole.peek(addr);
		else if (addr >= 0xc020 && addr <= 0xcfff)
			return 0;

		if (used[addr])
		{
			return memory[addr] & 0xff;
		}
		else
		{
			if (addr < 256) {
				System.out.println("Warning: address "
					+ Integer.toHexString(addr) + " read before written to.");
				used[addr] = true;	// only warn once.
				return memory[addr] & 0xff;
			}
			else {
				throw new UnusedAddressException(addr);
			}
		}
	}

	public void poke(int addr, int value) throws BadAddressException, BadValueException
	{
		if (addr < 0 || addr > 0xffff)
			throw new BadAddressException(Integer.toString(addr, 16));

		if (value < -128 || value > 255)
		{
			throw new BadValueException();
		}

		if (addr >= 0xc000 && addr <= 0xcfff)
		{
			theConsole.poke(addr, value);
			return;
		}

		value &= 0xff;
		memory[addr] = (byte) (value);
		used[addr] = true;
		if ((addr >= 0x0400 && addr <= 0x07ff) ||
			(addr >= 0x0800 && addr <= 0x0bff) ||
			(addr >= 0x2000 && addr <= 0x3fff) ||
			(addr >= 0x4000 && addr <= 0x5fff))
		{
			theConsole.poke(addr, value);
		}
	}
	
	public boolean validAddress(int addr) throws EmulatorException
	{
		if (addr < 0 || addr > 0xffff)
			throw new BadAddressException(Integer.toString(addr, 16));
		return used[addr];
	}
}