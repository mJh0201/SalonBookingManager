package reservation;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import util.DBUtil;

public class ReservationDAO {

	// 1. 고객 본인 확인(고객 이름 + 고객 전화번호 입력)
//	public List<ReservationDTO> reservation_selectByCondition(String customer_name, String customer_phone) {
//		
//		CustomerDAO cus_dao = new CustomerDAO();
//		CustomerDTO cus_dto = new CustomerDTO();
//		
//		cus_dto = cus_dao.customer_selectById(customer_name, customer_phone);
//		if(cus_dto == null) {
//			System.out.println("등록된 고객이 아닙니다.");
//			return null;
//		}
//		
//		Connection conn = null;
//		PreparedStatement st = null;
//		ResultSet rs = null;
//
//		String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_NAME = ? AND CUSTOMER_PHONE =?";
//
//		List<ReservationDTO> designer_list = new ArrayList<>();
//
//	}
	
	
	// id로 select
	public ReservationDTO reservation_selectById(int res_id) {
	    String sql = "SELECT * FROM RESERVATION WHERE RESERVE_ID = ?";
	    Connection conn = null;
	    PreparedStatement st = null;
	    ResultSet rs = null;
	    ReservationDTO dto = null;

	    try {
	        conn = DBUtil.dbConnect();
	        st = conn.prepareStatement(sql);
	        st.setInt(1, res_id);
	        rs = st.executeQuery();

	        if (rs.next()) {
	            dto = makeReservation(rs);   // 너가 기존에 쓰는 makeReservation() 있지 그거
	        }

	    } catch(SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBUtil.dbDisconnect(conn, st, rs);
	    }

	    return dto;
	}
	
	// 1. 예약 등록
	public String reservation_insert(ReservationDTO res) {
		String message = null;
		Connection conn = null;
		PreparedStatement st = null;
		CallableStatement st2 = null;
		
//		String sql = "INSERT INTO RESERVATION(RESERVE_ID, RESERVE_DATE, RESERVE_TIME, RESERVE_STATUS, DESIGNER_ID, CUSTOMER_ID, SERVICE_ID) "
//				+ "VALUES (SEQ_RESERVE_ID.NEXTVAL, ?, ?, ?, ?, ?, ?) " + "RETURNING RESERVE_ID INTO ? ";
		String sql =
			    "BEGIN "
			  + "INSERT INTO RESERVATION "
			  + "    (RESERVE_ID, RESERVE_DATE, RESERVE_TIME, RESERVE_STATUS, DESIGNER_ID, CUSTOMER_ID, SERVICE_ID) "
			  + "VALUES "
			  + "    (SEQ_RESERVE_ID.NEXTVAL, ?, ?, ?, ?, ?, ?) "
			  + "RETURNING RESERVE_ID INTO ?; "
			  + "END;";

		try {
			conn = DBUtil.dbConnect();
//			st = conn.prepareStatement(sql);
			st2 = conn.prepareCall(sql); // RETURNING RESERVE_ID INTO ? 구문(OUT 파라미터 때문에 사용)
			
			// in 파라미터
			st2.setDate(1, res.getReservation_date());
			st2.setString(2, res.getReserveTime());
			st2.setString(3, res.getReserveStatus());
			st2.setInt(4, res.getDesignerId());
			st2.setInt(5, res.getCustomerId());
			st2.setInt(6, res.getServiceId());
			
			// out 파라미터
			st2.registerOutParameter(7, Types.INTEGER);
			
			// SQL 실행
			int result = st2.executeUpdate();
			
			// OUT 파라미터 읽기
			int generated_id = st2.getInt(7);
			res.setReservation_id(generated_id);
			
			message = result + "건 입력";
			
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st2, null);
		}

		return message;
	}
	
	// 2. 날짜 + 디자이너 아이디 기준으로 예약 목록 조회
	public List<ReservationDTO> reservation_selectByCondition(Integer designer_id, Date reserve_date) {
		
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		 
		String sql = "SELECT * FROM RESERVATION WHERE RESERVE_DATE = ? AND DESIGNER_ID = ? AND RESERVE_STATUS = 'BOOKED'";
		
		List<ReservationDTO> reservation_list = new ArrayList<>();
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			// 순서와 타입 정확하게 맞춰서
			st.setDate(1, reserve_date);
			st.setInt(2, designer_id);
			rs = st.executeQuery(); // SELECT 실행
			// 결과를 ReservationDTO 객체로 변환해 리스트에 저장
			while(rs.next()) {
				// rs를 ReservationDTO로 변환
				ReservationDTO res = makeReservation(rs);
				reservation_list.add(res);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return reservation_list;
	}

	private ReservationDTO makeReservation(ResultSet rs) throws SQLException {
		ReservationDTO res = new ReservationDTO();
		//DB컬럼명과 일치 필수
		res.setReservation_id(rs.getInt("RESERVE_ID"));
		res.setReservation_date(rs.getDate("RESERVE_DATE"));
		res.setReserveTime(rs.getString("RESERVE_TIME"));
		res.setReserveStatus(rs.getString("RESERVE_STATUS"));
		res.setDesignerId(rs.getInt("DESIGNER_ID"));
		res.setCustomerId(rs.getInt("CUSTOMER_ID"));
		res.setServiceId(rs.getInt("SERVICE_ID"));
		return res;
	}
	
	// 3. 예약 후 고객에게 보여주는 확인목록
	public ReservationDTO reservation_selectOneReservation(Integer customer_id, Integer designer_id, Date date, String time) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM RESERVATION WHERE CUSTOMER_ID = ? AND DESIGNER_ID = ? AND RESERVE_DATE = ? AND RESERVE_TIME = ? AND RESERVE_STATUS = 'BOOKED'";
		ReservationDTO res = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, customer_id);
			st.setInt(2, designer_id);
			st.setDate(3, date);
			st.setString(4, time);
			rs = st.executeQuery();
			
			if(rs.next()) {
				res = makeReservation(rs);
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		return res;
	}
	
	// 4. 고객의 모든 예약 조회
	public List<ReservationDTO> reservation_selectByCustomer(Integer customer_id){
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;

		String sql = "SELECT * FROM RESERVATION WHERE CUSTOMER_ID = ? AND RESERVE_STATUS = 'BOOKED' ORDER BY RESERVE_DATE, RESERVE_TIME ";
		List<ReservationDTO> reservation_list = new ArrayList<>();

        try {
        	conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, customer_id);
	        rs = st.executeQuery();

	        while (rs.next()) {
	        	reservation_list.add(makeReservation(rs));
	        }
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
	        DBUtil.dbDisconnect(conn, st, rs);
	    }

		return reservation_list;
	}
	
	// 5. 고객의 예약 취소
	public int reservation_delete(Integer reserve_id) {
		String message = null;
		Connection conn = null;
		PreparedStatement st = null;
		String sql = "UPDATE RESERVATION SET RESERVE_STATUS = 'CANCELED' WHERE RESERVE_ID = ?";

		try {
			conn = DBUtil.dbConnect(); // 같이 넣어주기
			conn.setAutoCommit(false); // 기본은 AutoCommit()
			st = conn.prepareStatement(sql);
			st.setInt(1, reserve_id);
			int result = st.executeUpdate(); // 1 또는 0
			message = result + "건 삭제";
			conn.commit();
			return result;
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			return 0;
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}
		
	}
	
	// 6. 결제 업데이트
	public int updatePayment(int res_id, int pay_amount) {
		Connection conn = null;
		PreparedStatement st = null;
		String sql = "UPDATE RESERVATION SET PAYMENT_STATUS = 'Y', PAYMENT_AMOUNT = ? "
				+ "WHERE RESERVE_ID = ?";
		
		try {
			conn = DBUtil.dbConnect();
			conn.setAutoCommit(false);
			
			st = conn.prepareStatement(sql);		
			st.setInt(1, pay_amount);
			st.setInt(2, res_id);
			
			int result = st.executeUpdate();
			conn.commit();
			return result;
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			// TODO Auto-generated catch block
			return 0;
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}
	}
	
	// 예약 상태 변경(Paid)
	public void updateStatusToPaid(int res_id) {
		String sql = "UPDATE RESERVATION SET RESERVE_STATUS = 'PAID' WHERE RESERVE_ID = ?";
		Connection conn = null;
		PreparedStatement st = null;

		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, res_id);
			st.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}
	}
	
	
	
/*	// 테스트용 메인
	public static void main(String[] args) {
		
		ReservationDAO dao = new ReservationDAO();
		ReservationDTO dto = new ReservationDTO();
		
		dto.setReservation_date(Date.valueOf("2025-01-01"));
		dto.setReserveTime("10:30");
		dto.setReserveStatus("BOOKED");
		dto.setDesignerId(1);
		dto.setCustomerId(1);
		dto.setServiceId(1);

		String result = dao.reservation_insert(dto);
		System.out.println("insert test : " + result);
//
//		System.out.println("전체 조회 테스트");
//		dao.reservation_selectByCondition().forEach(System.out::println);

		System.out.println("예약 조회 테스트");
		List<ReservationDTO> list = dao.reservation_selectByCondition(1, Date.valueOf("2025-01-01"));
		System.out.println("조회 결과 : " + list);
		
		if(list.isEmpty()) {
			System.out.println("해당 날짜에 예약 없음");
		} else {
//			list.forEach(System.out::println);
		}

	}
*/
}
