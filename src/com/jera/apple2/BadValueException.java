/** Bad Value Exception */

package com.jera.apple2;

public class BadValueException extends EmulatorException 
{
	public BadValueException()
	{
		super();
	}

	public BadValueException(String s)
	{
		super(s);
	}
}