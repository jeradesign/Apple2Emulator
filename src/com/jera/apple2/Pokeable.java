package com.jera.apple2;

interface Pokeable
{
	public void poke(int addr, int value) throws BadAddressException;
}