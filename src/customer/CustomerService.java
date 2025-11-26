package customer;

import java.util.List;

public class CustomerService {
	
	CustomerDAO cusDAO = new CustomerDAO();
	
	// 고객 전체 조회
	public List<CustomerDTO> customer_selectAll(){
		return cusDAO.customer_selectAll();
	}
	
	// 고객 ID로 조회
	public CustomerDTO selectCustomerById(Integer id) {
	    return cusDAO.customer_selectById2(id);
	}
	
	// 고객 등록
	public String customer_insert(CustomerDTO cus) {
		return cusDAO.customer_insert(cus);
	}
	
	// 번호로 중복 여부 확인
	public boolean existByPhone(String phone) {
		return cusDAO.existByPhone(phone);
	}
	
	// 예약 확인(고객 이름 전화번호로 조회)
	public CustomerDTO checkCustomer(String cus_name, String cus_phone) {
		return cusDAO.customer_selectById(cus_name, cus_phone);
	}
	
	// 회원 정보 수정
	public String customer_update(CustomerDTO cus) {
		return cusDAO.customer_update(cus);
	}
	
//	// 회원 정보 업데이트
//	public void updateTotalSpent(Integer cus_id, int finalprice) {
//		cusDAO.updateTotalSpent(cus_id, finalprice);
//	}
	
	public void updateMileage(Integer cus_id, int mileage) {
	    cusDAO.updateMileage(cus_id, mileage);
	}
	
	// 마일리지 등급 산정
	public void updateGrade(Integer cus_id) {
	    cusDAO.updateGrade(cus_id);
	}
	
	// 총 금액 업데이트 해주기
	public void updateFinal(Integer cus_id, int finalprice) {
		CustomerDAO dao = new CustomerDAO();
		dao.updateTotalSpent(cus_id, finalprice);
	}

}
