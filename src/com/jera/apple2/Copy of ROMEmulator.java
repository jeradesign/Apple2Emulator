/* Emulate commonly used ROM entry points */

package com.jera.apple2;

public class ROMEmulator
{
	private static final int lineStart[] = {
		0x0400, 0x0480, 0x0500, 0x0580, 0x0600, 0x0680, 0x0700, 0x0780,
		0x0428, 0x04a8, 0x0528, 0x05a8, 0x0628, 0x06a8, 0x0728, 0x07a8,
		0x0450, 0x04d0, 0x0550, 0x05d0, 0x0650, 0x06d0, 0x0750, 0x07d0, 0x7d0 };	// TODO: is this right?
	
	public static final int WNDLFT	= 0x20;
	public static final int WNDWTH	= 0x21;
	public static final int WNDTOP	= 0x22;
	public static final int WNDBTM	= 0x23;
	
	public static final int CH		= 0x24;
	public static final int CV		= 0x25;
	public static final int GBASL	= 0x26;
	public static final int GBASH	= 0x27;

	public static final int BASL	= 0x28;
	public static final int BASH	= 0x29;
	public static final int BAS2L	= 0x2a;
	public static final int BAS2H	= 0x2b;

	public static final int COLOR	= 0x30;
	public static final int INVFLG	= 0x32;
	public static final int PROMPT	= 0x33;
	public static final int YSAV	= 0x34;

	public static final int CSWL	= 0x36;
	public static final int CSWH	= 0x37;
	public static final int KSWL	= 0x38;
	public static final int KSWH	= 0x39;

	public static final int ACC		= 0x45;
	public static final int XREG	= 0x46;
	public static final int YREG	= 0x47;
	public static final int STATUS	= 0x48;

	public static final int SPNT	= 0x49;
	public static final int RNDL	= 0x4e;
	public static final int RNDH	= 0x4f;
	
	public static boolean handleAddr(int addr, RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		if (addr == 0xfc10)
		{
			bs(theRAM, theRegs);
			return true;
		}
		else if (addr == 0xfc58)
		{
			home(theRAM, theRegs);
			return true;
		}
		else if (addr == 0xfc62)
		{
			cr(theRAM, theRegs);
			return true;
		}
		else if (addr == 0xfbfd)
		{
			vidout(theRAM, theRegs);
			return true;
		}
		else if (addr == 0xfded || addr == 0xfdf0)
		{
			vidout(theRAM, theRegs);
			return true;
		}

		return false;
	}

	public static void bs(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
if (true) {
		System.out.println("before bs:"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
		int ch = theRAM.peek(CH) - 1;
		if (ch >= 0)
		{
			theRAM.poke(CH, ch);
		}
		else
		{
			theRAM.poke(CH, theRAM.peek(WNDWTH) - 1);
			int cv = theRAM.peek(CV);
			if (cv > theRAM.peek(WNDTOP))
			{
				cv--;
				theRAM.poke(CV, cv);
				System.out.println("before bascalc"
				+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
				theRAM.poke(BASL, lineStart[cv] & 0xff);
				theRAM.poke(BASH, lineStart[cv] >>> 8);
				System.out.println("after bascalc"
				+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
				theRAM.poke(BASL, theRAM.peek(BASL) + theRAM.peek(WNDLFT));
				System.out.println("after WNDLFT adjust"
				+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
			}
		}
		System.out.println("after bs:"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
}
	}
	
	public static void cr(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
if (true) {
		System.out.println("before cr:"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
		theRAM.poke(CH, 0);
		int cv = theRAM.peek(CV);
		cv++;
		if (cv >= theRAM.peek(WNDBTM))
		{
			theRAM.poke(cv, theRAM.peek(WNDBTM));
			scroll(theRAM, theRegs);
		}
		else
		{
			theRAM.poke(CV, cv);
			System.out.println("before bascalc"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
			bascalc(theRAM, theRegs);
			System.out.println("after bascalc"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
			theRAM.poke(BASL, theRAM.peek(BASL) + theRAM.peek(WNDLFT));
			System.out.println("after WNDLFT adjust"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH)));
			
		}
		System.out.println("after cr:"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
}
	}
	
	public static void scroll(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		int cvSave = theRAM.peek(CV);
		
		for (int i = theRAM.peek(WNDTOP); i < theRAM.peek(WNDBTM-1); i++)
		{
			int fromAddr = lineStart[i+1];
			int toAddr = lineStart[i];
			for (int j = theRAM.peek(WNDLFT); j < theRAM.peek(WNDLFT) + theRAM.peek(WNDWTH); j++)
			{
				theRAM.poke(toAddr + j, theRAM.peek(fromAddr + j));
			}
		}
	}
	
	public static void bascalc(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		theRAM.poke(BASL, lineStart[theRAM.peek(CV)] & 0xff);
		theRAM.poke(BASH, lineStart[theRAM.peek(CV)] >>> 8);
	}
	
	public static void home(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		System.out.println("Home");
		
//		for (int i=0x00; i<=0xff; i++)
//			theRAM.poke(i, 0);

		theRAM.poke(0xf7, 0x00);
		theRAM.poke(0xf6, 0x00);
		theRAM.poke(0xf9, 0x00);
		theRAM.poke(0xf8, 0x00);

		theRAM.poke(0x20, 0x00);	// left
		theRAM.poke(0x21, 0x28);	// width
		theRAM.poke(0x22, 0x00);	// top
		theRAM.poke(0x23, 0x18);	// height

		theRAM.poke(0x24, 0x00);	// cursor X
		theRAM.poke(0x25, 0x00);	// cursor Y
		
		theRAM.poke(0x28, 0x00);	// BASL
		theRAM.poke(0x29, 0x04);	// BASH
		
		for (int i=0x0400; i<0x0800; i++)
			theRAM.poke(i, 0xa0);	// fill screen memory with spaces
	}
	
	public static void vidout(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		System.out.println("before vidout: CHAR=" + (char) (theRegs.aReg.value & 0x7f)
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));

		if ((theRegs.aReg.value & 0x7f) == 0x0d)
		{
			crout(theRAM, theRegs);
			System.out.println("after vidout: CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
				+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
				+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
			return;
		}
		
		theRAM.poke(theRAM.peek(BASL) + 256 * theRAM.peek(BASH) + theRAM.peek(CH),
			theRegs.aReg.value);
		theRAM.poke(CH, theRAM.peek(CH) + 1);
		if (theRAM.peek(CH) >= theRAM.peek(WNDWTH))
		{
			crout(theRAM, theRegs);
		}
		System.out.println("after vidout:"
			+ ", BASE = " + Integer.toHexString(theRAM.peek(BASL) + 256 * theRAM.peek(BASH))
			+ ", CH=" + theRAM.peek(CH) + ", CV=" + theRAM.peek(CV)
			+ ", WNDTOP=" + theRAM.peek(WNDTOP) + ", WNDBTM=" + theRAM.peek(WNDBTM)
			+ ", WNDLFT=" + theRAM.peek(WNDLFT) + ", WNDWTH=" + theRAM.peek(WNDWTH));
	}

	public static void cout(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		char c = (char) theRegs.aReg.getValue();
		c &= 0x7f;

		if (c=='\u000d')
		{
			crout(theRAM, theRegs);
			return;
		}
		
		if (c < ' ')
			{ System.out.print("$"); HexUtil.printByte(c); }
		else
			System.out.print((char) (theRegs.aReg.getValue() & 0x7f));
		theRAM.poke(0x24, theRAM.peek(0x24) + 1);
		if (theRAM.peek(0x24) >= (theRAM.peek(0x20) + theRAM.peek(0x21)))
		{
			crout(theRAM, theRegs);
		}
	}
	
	public static void basecalc(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
		int newBase = lineStart[theRAM.peek(0x25)];
		theRAM.poke(0x28, newBase & 0xff);
		theRAM.poke(0x29, newBase >>> 8);
	}
	
	public static void crout(RAM theRAM, RegSet theRegs) throws EmulatorException
	{
			theRAM.poke(CH, 0);
			if (theRAM.peek(CV) < theRAM.peek(WNDTOP) + theRAM.peek(WNDBTM))
			{
				theRAM.poke(CV, theRAM.peek(CV) + 1);
				basecalc(theRAM, theRegs);
				theRAM.poke(BASL, theRAM.peek(BASL) + theRAM.peek(WNDLFT));
			}
			else
			{
				scroll(theRAM, theRegs);
			}
    }
}