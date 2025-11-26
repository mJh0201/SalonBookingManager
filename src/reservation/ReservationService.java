package reservation;

import java.sql.Date;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import customer.CustomerDAO;
import customer.CustomerDTO;
import designer.DesignerDTO;
import designer.DesignerService;
import payment.PaymentDAO;
import payment.PaymentDTO;
import payment.PaymentService;
import rs.RSDAO;
import rs.RSDTO;
import service.ServiceDTO;
import service.ServiceService;

public class ReservationService {
	// DAO 객체를 Service에서 생성해 보유
	// Service는 DAO에 요청을 위임하는 역할
	ReservationDAO resDAO = new ReservationDAO();
	
	ServiceService ser = new ServiceService();
	
	/*
	 * DAO는 데이터베이스 접근만 담당하므로
	 * Controller와 DAO 사이에서 데이터를 가공할 때,
	 * 여러 DAO를 조합하거나, 추가적 검증은 Service 계층에서 수행
	 * 
	 * --> 그래서 밑의 로직을 DAO에서 Service로 이동시킴
	 * 1. 종료시간 계산
	 * 2. 예약 시간 겹치는지 판단
	 * 3. 예약 가능한지 판단
	 * 4. 예약 시간 슬롯 만들기
	 * 5. 가능한 시간대 보여주기
	 */
	
	// 예약 가능 시간대 조회
//	* 1. 예약 타임슬롯 생성
	public List<String> reservation_generateTimeSlot() {

		List<String> timeslot_list = new ArrayList<String>();

		// 매장 오픈~클로징 시간
		int start_hour = 10;
		int start_min = 30;
		int end_hour = 17;
		int end_min = 30;

		boolean reserveOk = false;

		while (!reserveOk) {
			String reserve_timeslot = String.format("%02d:%02d", start_hour, start_min);
			timeslot_list.add(reserve_timeslot);

			// 30분단위로 예약 시간 가능
			start_min += 30;
			if (start_min == 60) {
				start_min = 0;
				start_hour += 1;
			}

			if (start_hour > end_hour || (start_hour == end_hour && start_min > end_min)) {
				reserveOk = true;
			}
		}
		return timeslot_list;

	}

//	* 2. 시술이 끝나는 시간을 return
	public String reservation_calculateServiceTime(String start_time, int service_time) {
		// 입력 받은 시간 / 분 나누기

		String[] arr = start_time.split(":");
		int hour = Integer.parseInt(arr[0].trim());
		int min = Integer.parseInt(arr[1].trim());

		min += service_time;
		while (min >= 60) {
			min -= 60;
			hour += 1;
		}

		return String.format("%02d:%02d", hour, min);
	}

//	*3. 예약 시간 겹침 판단
	public boolean reservation_isOverlap(String startA, String endA, String startB, String endB) {
		// 첫번째 예약 startA~endA
		// 두번째 예약 startB~endB
		// 예약이 겹치지 않을 조건 : startA > endB && endA <startB
		// compareTo() -> startA가 endB보다 작으면 음수
		// endA가 startB보다 크면 양수
		// 리턴값으로 예약이 불가능할 때의 불린값을 구한다
		return (startA.compareTo(endB) < 0) && (endA.compareTo(startB) > 0);
	}

//	*4. 예약 가능 판단(매우중요)
	public boolean reservation_isAvailable(String pre_service_start, String pre_service_end,
			List<ReservationDTO> existList) {
//		// (시술 시작시간, 끝나는 시간, 존재하는 예약 리스트, 예약별 소모 시간)
//		for (ReservationDTO data : existList) {
//			// ReservationDTO 객체들을 하나씩 가져와서 예약 1건 데이터 보기
//			String service_start = data.getReserveTime();
//			String service_end = reservation_calculateServiceTime(service_start, serviceMinutes);
//
//			if (reservation_isOverlap(pre_service_start, pre_service_end, service_start, service_end)) {
//				// 예약시간이 겹친다면
//				return false;
//			}
//
//		}
		
		// 새로 예약하는 시술 시작 시간/ 끝 시간
		LocalTime start = LocalTime.parse(pre_service_start);
		LocalTime end = LocalTime.parse(pre_service_end);
		
		//취소된 예약은 무시하기
		for(ReservationDTO data : existList) {
			
			if(!"BOOKED".equals(data.getReserveStatus())) {
				continue;
			}
			
			// 기존에 있던 예약
			LocalTime existStart = LocalTime.parse(data.getReserveTime());
			
			// 서비스 시간 조회(30인지 90인지)
			ServiceDTO existService = ser.selectService(data.getServiceId());
			int existMinutes = existService.getService_time();
			
			LocalTime existEnd = existStart.plusMinutes(existMinutes);
			
			// 겹침여부 확인(중요)
			// 새로 예약 시작 < 기존 예약 끝 && 새로 예약 끝 > 기존 예약 시작
			boolean isOverlap = start.isBefore(existEnd) && end.isAfter(existStart);
			if(isOverlap) {
				return false; // 두 조건 다 충족돼야 예약 가능
			}
		}

		return true; // 예약 시간 겹치지 않음
	}

//	*5. 예약 가능 시간대 조회
	public List<String> reservation_takeReservation(Date date, Integer designerId, Integer serviceMinutes) {
		// 예약 가능 시간 슬롯 목록
		List<String> availableTimeSlot = new ArrayList<>();
		// 전체 time slot
		List<String> allTimeSlot = reservation_generateTimeSlot();
		// 선택한 디자이너의 예약 목록
		List<ReservationDTO> existReservation = resDAO.reservation_selectByCondition(designerId, date);

		// 예약 가능 확인
		for (String data : allTimeSlot) {
			// allTimeSlot에서 가져오는 data = service start
//			String service_end = reservation_calculateServiceTime(data, serviceMinutes);
			
			// 시작 시간대만 체크해서 오류가 됐다.
//			if (reservation_isAvailable(data, service_end, existReservation, serviceMinutes)) {
				// 새로 예약하려고 시도중인 시간대 -> 예약 가능 -> 예약 슬롯에 추가
//				availableTimeSlot.add(data);
//			}
			
			// 신규 예약 시간계산
			// 새 예약 시작시간
			LocalTime start = LocalTime.parse(data); // 시간 객체
			// 새 예약 끝나는 시간
			LocalTime end = start.plusMinutes(serviceMinutes);
			
			String localtime_end = end.toString(); // 시간 객체 localtime end를 reserve_isAvailable()에 쓸 String으로 변환
			
			boolean is_reservationOk = reservation_isAvailable(data, localtime_end, existReservation);
			
			if(is_reservationOk) {
				availableTimeSlot.add(data);
			}
		}

		return availableTimeSlot;
	}
		
	// 시술 선택 -> ServiceService로 이동
//	public ServiceDTO service_selectService(Integer id) {
//		ServiceDAO ser = new ServiceDAO();
//		return ser.service_selectById(id);
//	}
	
	// 디자이너 선택 -> DesignerService로 이동
//	public DesignerDTO reservation_selectDesigner(Integer id) {
//		DesignerDAO des = new DesignerDAO();
//		return des.designer_selectById(id);
//	}
	
	// 예약 확인 -> CustomerService로 이동
//	public CustomerDTO reservation_checkCustomer(String name, String phone) {
//		CustomerDAO cus = new CustomerDAO();
//		return cus.customer_selectById(name, phone);
//	}
	
	// 예약 등록
	public String reservation_insert(ReservationDTO res) {
		return resDAO.reservation_insert(res);
	}
	
	// 예약 조회(디자이너 id, 예약 시간)
	public List<ReservationDTO> reservation_selectByCondition(Integer designer_id, Date reserve_date) {
		return resDAO.reservation_selectByCondition(designer_id, reserve_date);
	}
	
	// 예약 후 고객 정보 출력용 조회(고객 id, 예약 날짜, 예약 시간)
	public ReservationDTO reservation_selectOneReservation(Integer customer_id, Integer designer_id, Date date, String time) {
		return resDAO.reservation_selectOneReservation(customer_id, designer_id, date, time);
	}
	
	// 고객 아이디로 예약 조회
	public List<ReservationDTO> reservation_selectByCustomer(Integer customer_id){
		return resDAO.reservation_selectByCustomer(customer_id);
	}
	
	// 고객 아이디로 예약 취소
	public int reservation_delete(Integer reserve_id) {
		return resDAO.reservation_delete(reserve_id);
	}
	
	
	
	// 디자이너 직급별 추가 금액
	public int getExtraPrice(String rank) {
		int extraprice = 0;
		switch(rank) {
		case "실장" ->{extraprice = 30000; return extraprice;}
		case "부원장" ->{extraprice = 50000; return extraprice;}
		case "원장" ->{extraprice = 80000; return extraprice;}
		default -> {extraprice = 0; return extraprice;} // 디자이너
		}
	}
	
	// 시술 예약을 여러개 받기
	public void insertRS(Integer reserveId, Integer designerId, List<ServiceDTO> services) {
		DesignerService des_ser = new DesignerService();
		RSDAO rsDAO = new RSDAO();
		
		// 디자이너 조회(직급)
		DesignerDTO desDTO = des_ser.selectDesigner(designerId);
		String rank = desDTO.getDesigner_rank();
		int extra_price = getExtraPrice(rank);
		
		// 시술 예약 여러개 저장 (서비스 하나당 RSDTO 객체로 -> insert)
		for(ServiceDTO data : services) {
			RSDTO rsDTO = new RSDTO(); // 반드시 반복문 안에 있어야 함
			rsDTO.setReserveId(reserveId);
			rsDTO.setServiceId(data.getService_id());
			rsDTO.setBasePrice(data.getService_price());
			rsDTO.setExtraPrice(extra_price);
			rsDTO.setFinalPrice(data.getService_price()+extra_price);
			
			rsDAO.RS_insert(rsDTO);
		}
	}
	
	// 예약_id 기준 총 금액 계산하기
	public int calculateFinalAmount(Integer reserve_id) {
		RSDAO rsDAO = new RSDAO();
		List<RSDTO> rs_list = rsDAO.selectByReserveId(reserve_id);
		
		// 리스트 속 총 금액 더하기
		return rs_list.stream()
				 .mapToInt(RSDTO::getFinalPrice) // DTO를 숫자로 변환(rsDTO.getFinalPrice())
				 .sum();
	}
	
	// 마일리지 자동 계산
	public int calculateMileage(String grade, int totalPrice) {
	    double rate = 0.01; // 기본 BRONZE 1%

	    switch (grade) {
	        case "SILVER": rate = 0.03; break; // 3%
	        case "GOLD": rate = 0.05; break; // 5%
	        case "VIP": rate = 0.10; break; // 10%
	    }

	    return (int)(totalPrice * rate);
	}
	
	// 결제 상태 변경
	public void updateStatusToPaid(int res_id) {
	    resDAO.updateStatusToPaid(res_id);
	}
	
	public ReservationDTO reservation_selectById(int res_id){
		return resDAO.reservation_selectById(res_id);
	}
	
	// 결제 
	public String payReservation(int res_id) {

	    // 1) 예약 조회
	    ReservationDTO resDTO = resDAO.reservation_selectById(res_id);
	    if (resDTO == null) return "해당 예약 번호가 존재하지 않습니다.";

	    int customerId = resDTO.getCustomerId();
	    int designerId = resDTO.getDesignerId();
	    int serviceId = resDTO.getServiceId();

	    // 2) 여러 시술 금액 계산
	    int finalAmount = calculateFinalAmount(res_id);

	    // PaymentDTO 생성 -> 상태 변경(PAID)
	    PaymentDTO payDTO = new PaymentDTO();
	    payDTO.setReserve_id(res_id);
	    payDTO.setCustomer_id(customerId);
	    payDTO.setDesigner_id(designerId);
	    payDTO.setService_id(serviceId);
	    payDTO.setPayment_price(finalAmount);
	    payDTO.setPayment_status("PAID");

	    // 마일리지 계산
	    CustomerDAO cusDAO = new CustomerDAO();
	    CustomerDTO cusDTO = cusDAO.customer_selectById2(customerId);
	    int mileage = calculateMileage(cusDTO.getCustomer_grade(), finalAmount);
	    payDTO.setMileage_earned(mileage);

	    // 결제 INSERT
	    PaymentDAO payDAO = new PaymentDAO();
	    payDAO.insertPayment(payDTO);

	    // 고객 정보 업데이트
	    cusDAO.updateTotalSpent(customerId, finalAmount);
	    cusDAO.updateMileage(customerId, mileage);
	    cusDAO.updateGrade(customerId);

//	    // 프로시저(매출 생성)
//	    int result = payDAO.insertSalesByPaymentId(payDTO.getPayment_id());
//	    if(result == 0) {
//	    	System.out.println("매출 등록 프로시저 오류");
//	    }	    
	    return "결제가 완료되었습니다. :)";
	    
	}
	
	
	
	// 회원 정보 업데이트
//		public void updateFinal(Integer cus_id, int finalprice) {
//			cusDAO.updateTotalSpent(cus_id, finalprice);
//		}

}
