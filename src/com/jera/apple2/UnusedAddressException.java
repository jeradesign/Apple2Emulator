/** Unused Address Exception */

package com.jera.apple2;

public class UnusedAddressException extends EmulatorException 
{
	int addr;
	
	private UnusedAddressException()
	{
		super();
	}

	public UnusedAddressException(int addr)
	{
		super(Integer.toString(addr, 16));
		this.addr = addr;
	}
}