package controller;

import java.util.Scanner;

/*
 * controller interface 만드는 이유 => controller들의 구조를 통일 시키려고
 * 코드는 더 깔끔해지고, 유지보수가 쉬워지므로 객체지향과 어울리는 구조가 됨
 */
public interface ControllerInterface {
	public abstract void execute(Scanner sc);
//	public abstract void run();
}
