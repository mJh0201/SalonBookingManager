package controller;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import customer.CustomerDTO;
import customer.CustomerService;
import designer.DesignerDTO;
import designer.DesignerService;
import reservation.ReservationDTO;
import reservation.ReservationService;
import rs.RSDAO;
import rs.RSDTO;
import service.ServiceDTO;
import service.ServiceService;
import view.CustomerView;
import view.ReservationView;


public class CustomerController implements ControllerInterface{
	Scanner sc = new Scanner(System.in);
	
	ReservationService resService = new ReservationService();
	CustomerService cusService = new CustomerService();
	DesignerService desService = new DesignerService();
	ServiceService serService = new ServiceService();
	
	private boolean exitCustomerMenu;

	@Override
	public void execute(Scanner sc) {
		this.sc = sc;
		exitCustomerMenu = false;
		while(!exitCustomerMenu) {
			CustomerView.menu();

			String job = sc.nextLine();
			switch(job) {
			case "0"->{f_updateInfo();}
			//예약 절차
			case "1"->{f_startReservation();}
			case "2"->{f_selectReservation();}
			case "3"->{f_payReservation();}
			case "4"->{f_deleteReservation();}
			case "999"->{System.out.println("이전 메뉴로 돌아갑니다."); exitCustomerMenu = true;} 
			default->{System.out.println("잘못된 입력입니다.");} 
			}	
		}		
	}

	private void f_updateInfo() {
		System.out.println("**고객 정보 변경**");
	    System.out.print("고객 이름 입력 : ");
	    String cus_name = sc.nextLine().trim();
	    System.out.print("고객 전화번호 입력 : ");
	    String cus_phone = sc.nextLine().trim();
	    
	    CustomerDTO cusDTO = cusService.checkCustomer(cus_name, cus_phone);
	    if (cusDTO == null) {
	        System.out.println("고객 정보를 찾을 수 없습니다.");
	        return;
	    }
	    
//	    CustomerView.detail_menu("CUSTOMER INFO");
	    CustomerView.printCustomerInfo(cusDTO);
	    
	    System.out.println("수정할 정보를 입력해주세요. (그대로 유지하려면 Enter)");
	    
	    System.out.print("수정할 이름: ");
	    String new_name = sc.nextLine().trim();
	    if (!new_name.isEmpty()) cusDTO.setCustomer_name(new_name);
	    
	    System.out.print("수정할 전화번호 : ");
	    String new_phone = sc.nextLine().trim();
	    if (!new_phone.isEmpty()) cusDTO.setCustomer_phone(new_phone);
	    
	    System.out.print("수정할 주소 : ");
	    String new_address = sc.nextLine().trim();
	    if (!new_address.isEmpty()) cusDTO.setCustomer_address(new_address);
	    
	    String message = cusService.customer_update(cusDTO);
	  
	    // 수정 확인 메세지 출력
	    CustomerView.alertPrint(message);
	    
	}

	private void f_selectReservation() {
		System.out.println("**예약을 조회합니다.**");
		System.out.print("고객 이름 입력 : ");
		String cus_name = sc.nextLine();
		System.out.print("고객 전화번호 입력 : ");
		String cus_phone = sc.nextLine();

		// 고객 객체 조회
		CustomerDTO cusDTO = cusService.checkCustomer(cus_name, cus_phone);
		if (cusDTO == null) {
			CustomerView.alertPrint("등록되지 않은 고객입니다.");
			return;
		}
		
		List<ReservationDTO> cus_list = resService.reservation_selectByCustomer(cusDTO.getCustomer_id());
		
		// 고객 등록은 있는데 예약이 없는 경우
		if (cus_list.isEmpty()) {
	        CustomerView.alertPrint("예약 내역이 없습니다.");
	        return;
	    }
		CustomerView.detail_menu("RESERVATION LIST");
		ReservationView.printReservationList(cus_list);
		
	}
	
	private void f_payReservation() {
		System.out.println("**결제 절차 시작**");

		// 1. 고객 확인
		System.out.print("고객 이름 입력 : ");
		String cus_name = sc.nextLine().trim();

		System.out.print("고객 전화번호 입력 : ");
		String cus_phone = sc.nextLine().trim();
		
		CustomerDTO cusDTO = cusService.checkCustomer(cus_name, cus_phone);
		
		if (cusDTO == null) {
			CustomerView.alertPrint("등록된 고객이 없습니다.");
			return;
		}
		
		// 2. 예약 내역 보기
		List<ReservationDTO> res_list = resService.reservation_selectByCustomer(cusDTO.getCustomer_id());
		if (res_list.isEmpty()) {
			CustomerView.alertPrint("예약 내역이 없습니다.");
			return;
		}
//		CustomerView.detail_menu("현재 결제 가능한 예약 목록");
		System.out.println("-----------------------------------------------------------");
		System.out.println("               현재 결제 가능한 예약 목록");
		System.out.println("-----------------------------------------------------------");
		ReservationView.printReservationList(res_list);
		
		// 3. 결제할 예약id 입력
		System.out.print("결제할 예약 번호 입력 : ");
		int res_id = Integer.parseInt(sc.nextLine());
		
//Reservation Service로 이동
		
//		boolean is_exists = false;
		
//		for (ReservationDTO data : res_list) {
//			if (data.getReservation_id() == res_id) {
//				is_exists = true;
//			}
//		}
		 String result = resService.payReservation(res_id);
		 CustomerView.alertPrint(result);
		 
//		if (!is_exists) {
//			CustomerView.alertPrint("해당 예약 번호가 존재하지 않습니다.");
//			return;
//		}
		
		//Reservation Service로 이동
//		// 4. 총 금액 계산
//		int finalAmount = resService.calculateFinalAmount(res_id);
//		
//		// 5. 결제 확인
//		System.out.println("총 결제 금액 : " + finalAmount + "원");
//		System.out.print("정말 결제하시겠습니까? (Y/N) : ");
//		String answer = sc.nextLine().trim().toUpperCase();
//		if (!answer.equals("Y")) {
//			CustomerView.alertPrint("결제가 취소되었습니다.");
//			return;
//		}
//		
//		// 6. 실제 결제 처리(DB 업데이트)
//		cusService.updateFinal(cusDTO.getCustomer_id(), finalAmount);
//		int mileage = resService.calculateMileage(cusDTO.getCustomer_grade(), finalAmount);
//		cusService.updateMileage(cusDTO.getCustomer_id(), mileage);
//		cusService.updateGrade(cusDTO.getCustomer_id());
//		resService.updateStatusToPaid(res_id);
//
//		CustomerView.alertPrint("결제 상태로 변경되었습니다. :)");
//		
//		// 7. 변경된 정보 보여주기
//		ReservationDTO resDetail = resService.reservation_selectById(res_id);
//		CustomerDTO updateCustomer = cusService.selectCustomerById(cusDTO.getCustomer_id());
//		DesignerDTO desDTO = desService.selectDesigner(resDetail.getDesignerId()); 
//		List<RSDTO> rs_list = new RSDAO().selectByReserveId(res_id);
//
//		ReservationView.printReservationDetail(
//				resService.reservation_selectById(res_id),
//				updateCustomer,
//				desDTO,
//				rs_list,
//				finalAmount
//		);
		
	}

	private void f_deleteReservation() {
		System.out.println("**취소 절차 시작**");
		
		// 1. 고객 인증
		System.out.print("고객 이름 입력 : ");
		String cus_name = sc.nextLine().trim();

		System.out.print("고객 전화번호 입력 : ");
		String cus_phone = sc.nextLine().trim();
		
		CustomerDTO cusDTO = cusService.checkCustomer(cus_name, cus_phone);
		
		if(cusDTO == null) {
			CustomerView.alertPrint("등록된 고객이 아닙니다. 등록해주세요. :)");
			return;
		}
		
		// 2. 예약 목록 보여주기
		List<ReservationDTO> res_list = resService.reservation_selectByCustomer(cusDTO.getCustomer_id());
		if(res_list.isEmpty()) {
			CustomerView.alertPrint("현재 예약이 없습니다.");
			return;
		}
		
		CustomerView.detail_menu("현재 예약 목록");
		ReservationView.printReservationList(res_list);
		
		// 3. 예약 번호로 취소
		System.out.print("취소할 예약 번호 입력 : ");
		int res_id = Integer.parseInt(sc.nextLine());
		
		// res_list 안 예약id가 res_id랑 같은지 확인
		// anyMatch(list 안 요소 중 조건(data -> data.getReservation_id() == res_id)을 만족하는 것이 하나라도 있으면 true)
//		boolean is_exist = res_list.stream().anyMatch(data -> data.getReservation_id() == res_id);
		boolean is_exist = false;
		for(ReservationDTO data : res_list) {
			if(data.getReservation_id() == res_id) {
				is_exist = true;
				break;
			}
		}
		
		if(!is_exist) {
			CustomerView.detail_menu("해당 예약 번호가 존재하지 않습니다.");
			return;
		}
		
		// 4. 실행
		int result = resService.reservation_delete(res_id);
		if(result == 1) {
			CustomerView.detail_menu("예약이 정상 취소 됐습니다.");
		}else {
			CustomerView.detail_menu("예약을 취소할 수 없습니다.");
		}
		// 예약 취소할 때 time slot을 걱정하지 않아도 된다.
		// 취소 예약은 status = 'cancelled'로 변하기 때문이다
		
				
	}
	
	// 중요!!
	private void f_startReservation() {
		CustomerDTO cus_dto;
		CustomerDTO new_cus_dto;
		System.out.println("**예약 절차 시작**");
		// 고객 확인
		System.out.print("고객 이름 입력 : ");
		String customer_name = sc.nextLine();
		System.out.print("고객 번호 입력 : ");
		String customer_phone = sc.nextLine();
		
		// 여기서 고객 존재 여부 확인 필요
		// 고객이 DB에 있으면 쭉 진행, 없으면 신규 고객으로 자동 등록
		cus_dto = cusService.checkCustomer(customer_name, customer_phone);
		if(cus_dto == null) {
			System.out.println("-----------------------------------------------------------");
			System.out.println("       잘못된 고객 정보입니다. 신규 고객이신가요?");
			System.out.println("-----------------------------------------------------------");
			System.out.print("Y/N : ");
			String answer = sc.nextLine().trim().toUpperCase();
			if(!answer.equals("Y")) {
				CustomerView.detail_menu("입력을 다시 진행할게요~");
				return; // 메뉴로 돌아가기
			}
			
			System.out.println("새로 오셨군요? 반갑습니다 :)");
			new_cus_dto = new CustomerDTO();
			new_cus_dto.setCustomer_name(customer_name);
			new_cus_dto.setCustomer_phone(customer_phone);
			// 신규만 주소 입력하기
			System.out.print("고객 주소 입력 : ");
			String customer_address = sc.nextLine();
			new_cus_dto.setCustomer_address(customer_address);
			// 기존 고객이 비어있으면 고객 수정 메뉴 이용 필요
			
			// DB에 넣어주기
			cusService.customer_insert(new_cus_dto);
			// 등록된 고객 다시 조회(다시 select 해야 customer_id를 만들어준다)
			// (DB에는 들어가있지만, JAVA의 DTO에 pk가 없는 것)
			cus_dto = cusService.checkCustomer(customer_name, customer_phone); 
		}
		
		System.out.println(cus_dto.getCustomer_name() + "님 어서오세요.");
		
		CustomerView.detail_menu("OUR DESIGNER");
		
//		System.out.println("-----------------------------------------------------------");
//		System.out.println("                      OUR DESIGNER");
//		System.out.println("-----------------------------------------------------------");
		
		List<DesignerDTO> desList = desService.designer_selectAll();

		for (DesignerDTO data : desList) {
		    System.out.printf("(%d) %s [%s]\n", data.getDesigner_id(), data.getDesigner_name(), data.getDesigner_rank());
		}
		
		DesignerDTO desDTO = null;
		while(desDTO == null) {
			System.out.print("예약할 디자이너 번호 : ");
			Integer designer_id = Integer.parseInt(sc.nextLine());
			desDTO = desService.selectDesigner(designer_id);
			
			if(desDTO == null) {
				CustomerView.alertPrint("잘못된 정보 입력입니다. 다시 입력해주세요.");
			}
		}
		
		CustomerView.detail_menu("HAIR SALON PRICE TABLE");

//		System.out.println("-----------------------------------------------------------");
//		System.out.println("                 HAIR SALON PRICE TABLE");
//		System.out.println("-----------------------------------------------------------");
		
		List<ServiceDTO> serList = serService.service_selectAll(); // 시술 전체 목록
		List<ServiceDTO> selectList = new ArrayList<>(); // 고객이 선택한 시술 목록
		
		int extraPrice = resService.getExtraPrice(desDTO.getDesigner_rank());
		
		for (ServiceDTO data : serList) {
			// 가격표 이쁘게 수정하기, 직급별로 추가금 표시하기
			int finalPrice = data.getService_price() + extraPrice;
		    System.out.printf("(%d) %s / %d분 / 기본 %d원 + 직급추가 %d원 = 총 %d원\n",
		    data.getService_id(), data.getService_type(), data.getService_time(), data.getService_price(),
		    extraPrice, finalPrice);
		}
		
		ServiceDTO ser_dto = null;
		
		/* 시술 1가지만 입력 받기
		while (ser_dto == null) {
		    System.out.print("받고 싶은 시술 번호 : ");
		    Integer service_id = Integer.parseInt(sc.nextLine());
		    ser_dto = serService.selectService(service_id);

		    if (ser_dto == null) {
		    	CustomerView.alertPrint("잘못된 정보 입력입니다. 다시 입력해주세요.");
		    }
		}
		*/
		
		// 추가 시술 여부 묻기
		while(true) {
			System.out.print("받고 싶은 시술 번호 (0을 누르면 종료합니다.) : ");
			int choice = Integer.parseInt(sc.nextLine());
			
			if(choice == 0) {
				if(selectList.isEmpty()) {
					CustomerView.alertPrint("시술을 1개 이상 선택해주세요.");
					continue;
				}
				break;
			}
			
			ser_dto = serService.selectService(choice);
			if(ser_dto == null) {
				CustomerView.alertPrint("잘못된 입력입니다.");
				continue;
			}
			
			// 선택한 시술들을 serList에 쌓아두고 출력
			selectList.add(ser_dto);
			CustomerView.alertPrint("추가된 시술) " + ser_dto.getService_type());
		}
		
		// 예약할 날짜 입력
		Date reserve_date = null;
		boolean isStop = false;
		while(!isStop) {
			System.out.print("예약할 날짜 입력(YYYY-MM-DD) : ");
			String date = sc.nextLine().trim();
			reserve_date = Date.valueOf(date);
//			reserve_date = DateUtil.convertSQLDate(date);
			
			if(date.length() != 10) {
				CustomerView.alertPrint("형식이 잘못되었습니다.");
				continue;
			}
			
			Date today = new Date(System.currentTimeMillis()); // 오늘 날짜 구하기
//			DateUtil.convertSQLDate(today);
			
			// 단, 해당 날짜의 현재 시각을 기준으로 이후 시간대는 예약이 가능해야 한다.
			// 그냥 reserve_date.before()이렇게 하면 오늘 시간대는 예약할 수 없다 뜬다.
			if(reserve_date.toLocalDate().isBefore(today.toLocalDate())) {
				CustomerView.alertPrint("잘못된 날짜입니다.\n다시 선택해주세요");
				continue;
			}
			// 해당 날짜 + 예약이 비어있는 디자이너 + 시술 시간만큼 예약 가능한 슬롯
			List<String> availableList = resService.reservation_takeReservation
					(reserve_date, desDTO.getDesigner_id(), ser_dto.getService_time());
			if(availableList.isEmpty()) {
				CustomerView.alertPrint("해당 날짜에는 예약이 불가능합니다.\n다시 선택해주세요");
				continue;
			}
			// 해당 날짜의 시간 입력(오늘 날짜보다 이전의 날짜에는 예약 불가능)		
			
			CustomerView.detail_menu("RESERVATION TIME SLOT");
//			System.out.println("-----------------------------------------------------------");
//			System.out.println("                 RESERVATION TIME SLOT");
//			System.out.println("-----------------------------------------------------------");
			
			// 당일 예약의 경우 현재 시각 이후만 표시되어야 하므로 조건 추가
			LocalDate todayDate = LocalDate.now();
			LocalTime todayTime = LocalTime.now();
			boolean isToday = reserve_date.toLocalDate().isEqual(todayDate);
			
			List<String> filteredList = new ArrayList<>();
			
			for(String data : availableList) {
				if(isToday) {
					LocalTime slot = LocalTime.parse(data);
					if(slot.isBefore(todayTime)) {
						continue;
					}
				}
				filteredList.add(data);
			}
			
			ReservationView.printTimeSlots(filteredList);
			
			/*
			int n = 0;
			System.out.println("\n[오전]");
			for(int i = 0; i<availableList.size(); i++) {
				String data = availableList.get(i);
				int hour = Integer.parseInt(data.substring(0, 2));
				if(hour < 12) {
					System.out.printf("(%02d) [ " + data + " ]  ", i);
					n++;
					if(n % 3 == 0) {
						System.out.println();
					}
				}
			}
			
			System.out.print("\n[오후]\n");
			for(int i = 0; i<availableList.size(); i++) {
				String data = availableList.get(i);
				int hour = Integer.parseInt(data.substring(0, 2));
				if(hour >= 12) {
					System.out.printf("(%02d) [ " + data + " ]  ", i);
					n++;
					if(n % 3 == 0) {
						System.out.println();
					}
				}
			}
			
			System.out.println();
			*/
			
			// 사용자가 예약할 시간 입력
			int index = -1;
			while(true) {
				if(filteredList.isEmpty()) {
					CustomerView.alertPrint("예약이 불가능해 이전으로 돌아갑니다.");
					return;
				}
				System.out.print("예약할 시간을 선택해주세요 : ");
				String input = sc.nextLine();
				try {
					int choice = Integer.parseInt(input);
					if(choice >= 0 && choice < filteredList.size()) {
						index = choice;
						break;
					}
					CustomerView.alertPrint("잘못된 번호입니다. 다시입력해주세요.");
				} catch(NumberFormatException e) {
					CustomerView.alertPrint("정상적인 입력이 아닙니다.");
				}
			}
			/*System.out.print("예약할 시간을 선택해주세요 : ");
			int choice = Integer.parseInt(sc.nextLine());
			if (choice < 0 || choice >= availableList.size()) {
			    System.out.println("잘못된 입력입니다.");
			    return;
			}
			String res_time = availableList.get(choice);*/
			String res_time = filteredList.get(index);
			System.out.print(res_time);
			System.out.println(" 시간에 예약되었습니다. :)");
			
			ReservationDTO resDTO = new ReservationDTO();
			
			resDTO.setReservation_date(reserve_date);
			resDTO.setReserveTime(res_time);
			resDTO.setReserveStatus("BOOKED");
			resDTO.setDesignerId(desDTO.getDesigner_id());
			resDTO.setCustomerId(cus_dto.getCustomer_id());
			resDTO.setServiceId(ser_dto.getService_id());
			
			String message = resService.reservation_insert(resDTO); // 예약 insert 실행
			System.out.println("[확인용] " + message);
//			ReservationView.printReservation(resDTO);
			
			// 여러 시술 예약을 위한 insert
			int res_id = resDTO.getReservation_id();
			// 선택한 시술들이 들어있는 list를 넣어야 한다(헷갈리지 않게 조심)
			resService.insertRS(res_id, desDTO.getDesigner_id(), selectList);
//			ReservationView.printReservation(res_dto);
			
			RSDAO rsDAO = new RSDAO();
			// 여러 시술 정보 리스트, 총 시술 금액 계산
			List<RSDTO> rs_list = rsDAO.selectByReserveId(res_id);
			for(RSDTO data : rs_list) {
				System.out.println("- 서비스ID " + data.getServiceId()
		        + " | 기본 " + data.getBasePrice()
		        + " | 추가 " + data.getExtraPrice()
		        + " | 총 " + data.getFinalPrice());
			}
			// Insert 후에 DB에서 다시 SELECT
			CustomerDTO cusDTO = cusService.selectCustomerById(resDTO.getCustomerId());
			DesignerDTO desDTO2 = desService.selectDesigner(resDTO.getDesignerId());
			int finalAmount = resService.calculateFinalAmount(res_id);
			
			// 업데이트 해주기(총금액, 마일리지, 등급) -> 결제시 업데이트
//			cusService.updateFinal(cusDTO.getCustomer_id(), finalAmount);			
//			int mileage = resService.calculateMileage(cusDTO.getCustomer_grade(), finalAmount);
//			cusService.updateMileage(resDTO.getCustomerId(), mileage);
//			cusService.updateGrade(resDTO.getCustomerId());
//			
			// 변경된 고객정보 조회
			CustomerDTO updateCustomer = cusService.selectCustomerById(resDTO.getCustomerId());
			
			// 변경된 고객 정보로 출력
			ReservationView.printReservationDetail(resDTO, updateCustomer, desDTO2, rs_list, finalAmount);

			
			// 메뉴로 빠져나가기
			isStop = true;
			exitCustomerMenu = true;
			
			/*
			System.out.println("\n[오전]");
			for(String data : availableList) {
				int hour = Integer.parseInt(data.substring(0, 2));
				if(hour < 12) {
					System.out.print("[ " + data + " ]  ");
				}
			}
			
			System.out.print("\n\n[오후]\n");
			for (String data : availableList) {
				int hour = Integer.parseInt(data.substring(0, 2)); // data의 시간만 뽑아내기 
				// 13시부터 오후
				if (hour >= 12) {
					System.out.print("[ " + data + " ]  ");
					n++;
					if(n % 3 == 0) {
						// 한 줄에 3개씩 띄우게끔
						System.out.println();
					}
				}
			}
			*/
		}
	}
}

