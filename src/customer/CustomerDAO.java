package customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.DBUtil;

// CustomerDAO → DesignerDAO → ServiceDAO 
// → ReservationDAO → PaymentDAO 순
public class CustomerDAO {
	// 1) 고객 전체 조회
	public List<CustomerDTO> customer_selectAll(){
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM CUSTOMERS ORDER BY CUSTOMER_ID";
		
		List<CustomerDTO> customer_list = new ArrayList<>();
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			rs = st.executeQuery(sql);
			
			while(rs.next()) {
				customer_list.add(makeCustomer(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		return customer_list;
	}
	
	// select 할때마다 CustomerDTO 생성하는 로직
	// DB컬럼 이름과 정확히 일치해야함
	private CustomerDTO makeCustomer(ResultSet rs) throws SQLException {
		CustomerDTO cus = new CustomerDTO();
		cus.setCustomer_id(rs.getInt("CUSTOMER_ID"));
		cus.setCustomer_name(rs.getString("CUSTOMER_NAME"));
		cus.setCustomer_phone(rs.getString("CUSTOMER_PHONE"));
		cus.setCustomer_address(rs.getString("CUSTOMER_ADDRESS"));
		cus.setCustomer_grade(rs.getString("CUSTOMER_GRADE"));
		cus.setCustomer_total_spent(rs.getInt("CUSTOMER_TOTAL_SPENT"));
		cus.setCustomer_mileage(rs.getInt("CUSTOMER_MILEAGE"));
		return cus;
	}
	
	// 2) 고객 한 건 조회(고개 이름, 번호로 조회)
	public CustomerDTO customer_selectById(String customer_name, String customer_phone) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_NAME = ? AND CUSTOMER_PHONE = ?";
		
		CustomerDTO cus = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setString(1, customer_name);
			st.setString(2, customer_phone);
			rs = st.executeQuery();
			
			if(rs.next()) {
				cus = makeCustomer(rs);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return cus;
	}
	
	// 3) 고객 예약 등록(이름, 전화번호, 주소)
	public String customer_insert(CustomerDTO cus) {
		String message = null;
        Connection conn = null;
        PreparedStatement st = null;
        
        //전화번호로 고객 중복 저장 체크
        if(existByPhone(cus.getCustomer_phone())) {
        	return "이미 등록된 고객입니다.";
        }

        String sql = "INSERT INTO CUSTOMERS(CUSTOMER_ID "
        		+ ", CUSTOMER_NAME"
        		+ ", CUSTOMER_PHONE"
        		+ ", CUSTOMER_ADDRESS) "
        		+ "VALUES(SEQ_CUSTOMER_ID.NEXTVAL,?,?,?)";
        try {
        	conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			
//			st.setInt(1, cus.getCustomer_id());
			st.setString(1, cus.getCustomer_name());
			st.setString(2, cus.getCustomer_phone());
			st.setString(3, cus.getCustomer_address());
			
			int result = st.executeUpdate();
			message = result + "건 입력";
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			 DBUtil.dbDisconnect(conn, st, null);
		}
        
        return message;
	}
	
	// 전화번호 중복 저장 여부 체크
	public boolean existByPhone(String phone) {
		String sql = "SELECT COUNT(*) FROM CUSTOMERS WHERE CUSTOMER_PHONE = ?";
		boolean exists = false;
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setString(1, phone);
			rs = st.executeQuery();
			
			if(rs.next()) {
				exists = (rs.getInt(1) > 0); // 중복 저장된 폰번호면 true
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			 DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return exists;
	}
	// 4) 고객 수정(고객이 수정 하는 항목들)
	public String customer_update(CustomerDTO cus) {
		Connection conn = null;
		PreparedStatement st = null;
		String message = null;
		
		StringBuffer sb = new StringBuffer("UPDATE CUSTOMERS SET ");
		List<Object> cus_list = new ArrayList<>();
		makeStringBuffer(cus.getCustomer_name(), "CUSTOMER_NAME", sb, cus_list);
		makeStringBuffer(cus.getCustomer_phone(), "CUSTOMER_PHONE", sb, cus_list);
		makeStringBuffer(cus.getCustomer_address(), "CUSTOMER_ADDRESS", sb, cus_list);
		
		// 마지막 항목 , 지우기 
		sb.deleteCharAt(sb.length()-1);
		// 공백 필수
		sb.append(" WHERE CUSTOMER_ID = ? ");
		
//		System.out.println(sb.toString());
		String sql = sb.toString();
		
		// 아무 값도 안 넣었을 때
		if(cus_list.size() == 0) {
			return "수정할 데이터가 없습니다.";
		}
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			int i = 0;
			// 들어온 수정된 정보 바인딩
			for(i = 0; i<cus_list.size(); i++) {
				st.setObject(i+1, cus_list.get(i));
			}
			// where절 바인딩
			st.setObject(i+1, cus.getCustomer_id());
			int result = st.executeUpdate();
			message = result + "건 수정 되었습니다.";
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}
		return message;
	}
	
	private void makeStringBuffer(Object data, String colName, StringBuffer sb, List<Object> cus_list) {
		// TODO Auto-generated method stub
		if(data != "" && data != null) {
			sb.append(colName + "= ?,");
			cus_list.add(data);
		}
	}

	public CustomerDTO customer_selectById2(Integer customer_id) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_ID = ?";
		
		CustomerDTO cus = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, customer_id);
			rs = st.executeQuery();
			
			if(rs.next()) {
				cus = makeCustomer(rs);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return cus;
	}
	
	// 5) 고객 업데이트
	public void updateTotalSpent(Integer cus_id, int finalprice) {
	    String sql = """
	    		UPDATE CUSTOMERS 
	    		SET CUSTOMER_TOTAL_SPENT = CUSTOMER_TOTAL_SPENT + ? 
	    		WHERE CUSTOMER_ID = ?
	    		""";

	    Connection conn = null;
	    PreparedStatement st = null;

	    try {
	        conn = DBUtil.dbConnect();
	        st = conn.prepareStatement(sql);
	        st.setInt(1, finalprice);
	        st.setInt(2, cus_id);
	        st.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.dbDisconnect(conn, st, null);
	    }
	}
	
	public void updateMileage(Integer cus_id, int mileage) {
		String sql = """
	    		UPDATE CUSTOMERS 
	    		SET CUSTOMER_MILEAGE = CUSTOMER_MILEAGE + ? 
	    		WHERE CUSTOMER_ID = ?
	    		""";
	    Connection conn = null;
	    PreparedStatement st = null;

	    try {
	        conn = DBUtil.dbConnect();
	        st = conn.prepareStatement(sql);
	        st.setInt(1, mileage);
	        st.setInt(2, cus_id);
	        st.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.dbDisconnect(conn, st, null);
	    }
	}
	
	// 고객 마일리지 등급 선정
	/*
	 * 0원 ~ 199,999원 → BRONZE
	 * 200,000원 ~ 499,999원 → SILVER
	 * 500,000원 ~ 999,999원 → GOLD
	 * 1,000,000원 이상 → VIP
	 */
	
	public void updateGrade(Integer cus_id) {
	    String sql = "SELECT CUSTOMER_TOTAL_SPENT FROM CUSTOMERS WHERE CUSTOMER_ID = ?";
	    Connection conn = null;
	    PreparedStatement st = null;
	    ResultSet rs = null;

	    int total = 0;

	    try {
	        conn = DBUtil.dbConnect();
	        st = conn.prepareStatement(sql);
	        st.setInt(1, cus_id);
	        rs = st.executeQuery();

	        if (rs.next()) {
	            total = rs.getInt("CUSTOMER_TOTAL_SPENT");
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.dbDisconnect(conn, st, rs);
	    }

	    // 기준에 따라 등급 산정
	    String grade = "BRONZE";
	    if (total >= 1_000_000) grade = "VIP";
	    else if (total >= 500_000) grade = "GOLD";
	    else if (total >= 200_000) grade = "SILVER";

	    // DB 업데이트
	    String sql2 = "UPDATE CUSTOMERS SET CUSTOMER_GRADE = ? WHERE CUSTOMER_ID = ?";

	    try {
	        conn = DBUtil.dbConnect();
	        st = conn.prepareStatement(sql2);
	        st.setString(1, grade);
	        st.setInt(2, cus_id);
	        st.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.dbDisconnect(conn, st, null);
	    }
	}
	
	/*
	// 테스트용 메인
	public static void main(String[] args) {
		 CustomerDAO dao = new CustomerDAO();
		 CustomerDTO dto = new CustomerDTO();
		 
		 dto.setCustomer_name("테스트");
		 dto.setCustomer_phone("010-0000-0000");
		 dto.setCustomer_address("테스트용 주소");
		 
		 String result = dao.customer_insert(dto);
		 System.out.println("insert test : " + result);
		 
		 System.out.println("전체 조회 테스트");
		 dao.customer_selectAll().forEach(System.out::println);
		 
		 System.out.println("고객 조회 테스트");
		 CustomerDTO my = dao.customer_selectById("테스트", "010-0000-0000");
		 System.out.println("조회 결과 : " + my);
		 
	}*/

}
