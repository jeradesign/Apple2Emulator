/** Bad Address Exception */

package com.jera.apple2;

public class BadAddressException extends EmulatorException 
{
	public BadAddressException()
	{
		super();
	}

	public BadAddressException(String s)
	{
		super(s);
	}
	
	public BadAddressException(int addr)
	{
		this("Illegal Address: 0x" + Integer.toHexString(addr));
	}
}