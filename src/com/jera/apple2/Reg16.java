/** 8-bit 6502 Register */

package com.jera.apple2;

public class Reg16
{
	int value;

	public Reg16(int value)
	{
		this.value = value;
	}
	
	public Reg16(Reg16 theReg)
	{
		this.value = theReg.getValue();
	}

	int getValue()
	{
		return this.value;
	}
	
	void setValue(int val)
	{
		this.value = val;
	}
	
	public Object clone()
	{
		return new Reg16(value);
	}
	
	public void print()
	{
		HexUtil.printWord(value);
	}
	
	int fetch()
	{
		int retval = this.value;
		this.value++;
		if (this.value>0xffff)
		{
			this.value = 0;
		}
		return retval;
	}
}