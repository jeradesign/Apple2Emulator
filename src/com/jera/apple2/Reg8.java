/** 8-bit 6502 Register */

package com.jera.apple2;

public class Reg8 implements Cloneable
{
	public static final boolean DEBUG = true;
	
	int value;

	public Reg8(int value)
	{
		setValue(value);
	}

	int getValue()
	{
//		if (value <= 0x7f)
			return value;
//		else
//			return value | 0xffffff00;	// sign extend;
	}
	
	void setValue(int value)
	{
		this.value = value & 0xff;
	}
	
	void setValue(int regValue, RegP pReg)
	{
		setValue(regValue);
		setStatus(pReg);
	}
	
	void setStatus(RegP pReg)
	{
		if (DEBUG && (value & 0xff) != value)
			throw new Error("Reg8 value outside 0x00..0xff!");

		if (value > 0x7f)
			pReg.sen();
		else
			pReg.cln();

		if (value == 0)
			pReg.sez();
		else
			pReg.clz();
	}
	
	public Object clone()
	{
		return new Reg8(value);
	}
	
	public void print()
	{
		HexUtil.printByte(this.value);
	}
	
	/* Decimal adjust accumulator */
	private void daa()
	{
		int loNyb = value & 0x0f;
		int hiNyb = (value & 0xf0) >> 4;
		if (loNyb > 9)
		{
			hiNyb++;
			loNyb %= 10;
		}
		if (hiNyb > 10)
		{
			hiNyb %= 10;
		}
		
		value = (loNyb | (hiNyb << 4));
	}

	public final void adc(int operand, RegP pReg)
	{
		value += operand;
		if (pReg.c())
		{
			value++;
		}

		if (pReg.d())
		{
			daa();
		}

		if (pReg.n() != (value > 0x7f))
		{
			pReg.sev();
		}
		else
		{
			pReg.clv();
		}
		
		if (value > 0xff)
		{
			pReg.sec();
		}
		else
		{
			pReg.clc();
		}
		
		value &= 0xff;
		
		setStatus(pReg);
	}

	public final void and(int operand, RegP pReg)
	{
		value &= operand;
		setStatus(pReg);
	}
	
	public final void asl(RegP pReg)
	{
		value <<= 1;
		if (value > 0xff)
			pReg.sec();
		else
			pReg.clc();

		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void bit(int operand, RegP pReg)
	{
		if (((value ^ operand) & 0xff) == 0)
			pReg.sez();
		else
			pReg.clz();

		if ((operand & 0x80) != 0)
			pReg.sen();
		else
			pReg.cln();

		if ((operand & 0x40) != 0)
		{
			pReg.sev();
		}
		else
		{
			pReg.clv();
		}
	}
	
	
	public final void cmp(int operand, RegP pReg)
	{
		int save = value;
		value -= operand;
		if (value < 0)
			pReg.clc();
		else
			pReg.sec();
		value &= 0xff;
		setStatus(pReg);
		value = save;
	}
	
	public final void dec(RegP pReg)
	{
		value--;
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void decNoTest()
	{
		value--;
		value &= 0xff;
	}
	
	public final void eor(int operand, RegP pReg)
	{
		value ^= operand;
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void inc(RegP pReg)
	{
		value++;
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void incNoTest()
	{
		value++;
		value &= 0xff;
	}
	
	public final void lsr(RegP pReg)
	{
		if ((value & 0x01) != 0)
			pReg.sec();
		else
			pReg.clc();

		value >>>= 1;
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void ora(int operand, RegP pReg)
	{
		value |= operand;
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void rol(RegP pReg)
	{
		boolean carry = (value & 0x80) != 0;
		value <<= 1;
		if (pReg.c())
			value |= 0x01;
		if (carry)
			pReg.sec();
		else
			pReg.clc();
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void ror(RegP pReg)
	{
		boolean carry = (value & 0x01) != 0;
		value >>>= 1;
		if (pReg.c())
			value |= 0x80;
		if (carry)
			pReg.sec();
		else
			pReg.clc();
		value &= 0xff;
		setStatus(pReg);
	}
	
	public final void sbc(int operand, RegP pReg)
	{
		value -= operand;
		if (!pReg.c())
		{
			value--;
		}

		if (pReg.d())
		{
			daa();
		}

		if (pReg.n() != (value > 0x7f))
		{
			pReg.sev();
		}
		else
		{
			pReg.clv();
		}
		
		if (value < 0)
		{
			pReg.clc();
		}
		else
		{
			pReg.sec();
		}
		
		value &= 0xff;
		
		setStatus(pReg);
	}

}
