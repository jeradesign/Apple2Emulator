/** Instruction Decoder */

package com.jera.apple2;

public class Decoder
{
//	DecoderReceiver dcr;

//	public Decoder(DecoderReceiver dcr)
//	{
//		this.dcr = dcr;
//	}

	public static void decode(RAM theRAM, Reg16 addr) throws BadAddressException, UnusedAddressException
	{
		int	instr =	theRAM.peek(addr.fetch());

		// handle branch
		if ((instr & 0x1f) == 0x010)
		{
			int value = theRAM.peek(addr.fetch());
			instr = (instr >> 9) & 0x07;
			switch (instr)
			{
			}
		}
	}

}