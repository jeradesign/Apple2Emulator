/** 6502 Status or "P" Register */

package com.jera.apple2;

public class RegP extends Reg8 implements Cloneable
{
	public RegP(int value)
	{
		super(value);
	}

	public Object clone()
	{
		return new RegP(value);
	}
	
	boolean c()
	{
		return ((this.value & carry) != 0);
	}
	
	boolean z()
	{
		return ((this.value & zero) != 0);
	}
	
	boolean i()
	{
		return ((this.value & interruptDisable) != 0);
	}
	
	boolean d()
	{
		return ((this.value & decimalMode) != 0);
	}
	
	boolean b()
	{
		return ((this.value & breakCommand) != 0);
	}
	
	boolean v()
	{
		return ((this.value & overflow) != 0);
	}
	
	boolean n()
	{
		return ((this.value & negative) != 0);
	}
	
	void clc()
	{
		this.value &= ~carry;
	}
	void sec()
	{
		this.value |= carry;
	}
	
	void clz()
	{
		this.value &= ~zero;
	}
	void sez()
	{
		this.value |= zero;
	}
	
	void cli()
	{
		this.value &= ~interruptDisable;
	}
	void sei()
	{
		this.value |= interruptDisable;
	}
	
	void cld()
	{
		this.value &= ~decimalMode;
	}
	void sed()
	{
		this.value |= decimalMode;
	}
	
	void clb()
	{
		this.value &= ~breakCommand;
	}
	void seb()
	{
		this.value |= breakCommand;
	}
	
	void clv()
	{
		this.value &= ~overflow;
	}
	void sev()
	{
		this.value |= overflow;
	}
	
	void cln()
	{
		this.value &= ~negative;
	}
	void sen()
	{
		this.value |= negative;
	}
	
	void test(int i)
	{
		if (i == 0)
			sez();
		else
			clz();
			
		if (i >= 128)
			sen();
		else
			cln();
	}
	
	final static int carry = 0x01;
	final static int zero = 0x02;
	final static int interruptDisable = 0x04;
	final static int decimalMode = 0x08;
	final static int breakCommand = 0x10;
	final static int overflow = 0x20;
	final static int negative = 0x80;
}