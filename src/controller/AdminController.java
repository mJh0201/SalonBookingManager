package controller;

import java.util.Scanner;

public class AdminController implements ControllerInterface{
	
	static Scanner sc = new Scanner(System.in);
	private boolean exitAdminMenu;

	@Override
	public void execute(Scanner sc) {
		this.sc = sc;
		
		
	}

}
