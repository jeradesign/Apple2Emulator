package com.jera.apple2;

import java.awt.FileDialog;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class HexUtil
{
	public static void printNybble(int i)
	{
		System.out.print(Integer.toHexString(i & 0x0f));
	}

	public static void printByte(int i)
	{
		i &= 0xff;
		printNybble(i >> 4);
		printNybble(i);
	}

	public static void printWord(int i)
	{
		i &= 0xffff;
		printByte(i >> 8);
		printByte(i);
	}

	public static void printLongWord(int i)
	{
		printWord(i >> 16);
		printWord(i);
	}

	public static void printChar(int c)
	{
		if (c >= ' ')
		{
			c = ' ';
		}
		System.out.print((char) c);
	}
}
