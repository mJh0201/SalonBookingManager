package payment;

import designer.DesignerDTO;
import service.ServiceDTO;

public class PaymentService {
	
	// DAO를 불러야하니까 만들어줘야한다
	PaymentDAO payDAO = new PaymentDAO();
	
	// 결제 금액 계산 (ServicePrice + Rank)
	// payment table에 insert
	
	public int calculateTotalPrice(ServiceDTO ser, DesignerDTO des) {
		int totalPrice = ser.getService_price(); // 시술 값
		int rankPrice = 0; // 직급별 추가금액
		
		switch(des.getDesigner_rank()) {
		case "실장" -> {rankPrice = 30000;}
		case "부원장" -> {rankPrice = 50000;}
		case "원장" -> {rankPrice = 80000;}
		default -> {rankPrice = 0;} // 디자이너 직급
		}
		return totalPrice + rankPrice;
	}
	
	public boolean is_existsPayment(int reserveId) {
		return payDAO.is_existsPayment(reserveId);
	}
	
	public void updatePaymentStatus(int reserveId) {
		payDAO.updatePaymentStatus(reserveId);
	}
	
	public String insertPayment(PaymentDTO dto) {
		return payDAO.insertPayment(dto);
	}
	
	// 2. 프로시저 호출 서비스
	public int insertSalesByPaymentId(int payment_id) {
		return payDAO.insertSalesByPaymentId(payment_id);
	}
	

}
