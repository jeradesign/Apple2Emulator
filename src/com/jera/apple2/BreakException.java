/** Break (BRK) Exception */

package com.jera.apple2;

public class BreakException extends EmulatorException
{
	public BreakException()
	{
		super();
	}

	public BreakException(String s)
	{
		super(s);
	}
}
