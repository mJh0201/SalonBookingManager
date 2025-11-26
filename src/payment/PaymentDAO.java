package payment;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import util.DBUtil;

public class PaymentDAO {
	
	//결제했는지 안했는지 찾기
	public boolean is_existsPayment(int reserveId) {
        String sql = "SELECT COUNT(*) FROM PAYMENT WHERE RESERVE_ID = ?";
        Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;

        boolean is_exists = false;

        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(sql);
            st.setInt(1, reserveId);
            rs = st.executeQuery();

            if (rs.next()) {
            	is_exists = (rs.getInt(1) > 0);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.dbDisconnect(conn, st, rs);
        }

        return is_exists;
    }
	
	// 결제 상태 업데이트 해주기(pending(default) -> paid)
	public void updatePaymentStatus(int reserveId) {
        String sql = """
                UPDATE PAYMENT
                SET PAYMENT_STATUS = 'PAID'
                WHERE RESERVE_ID = ?
                """;

        Connection conn = null;
        PreparedStatement st = null;

        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(sql);
            st.setInt(1, reserveId);
            st.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.dbDisconnect(conn, st, null);
        }
    }
	
	
	// payment테이블에 insert
	public String insertPayment(PaymentDTO dto) {
		String sql = """
				INSERT INTO PAYMENT
				(
				    PAYMENT_ID,
				    PAYMENT_PRICE,
				    PAYMENT_STATUS,
				    PAYMENT_DATE,
				    MILEAGE_EARNED,
				    DESIGNER_ID,
				    CUSTOMER_ID,
				    SERVICE_ID,
				    RESERVE_ID
				) VALUES(SEQ_PAYMENT_ID.NEXTVAL, ?, ?, SYSDATE, ?, ?, ?, ?, ?)
				""";

		Connection conn = null;
		PreparedStatement st = null;
		String message = null;

		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);

			st.setInt(1, dto.getPayment_price()); // PK
			st.setString(2, dto.getPayment_status());
			st.setInt(3, dto.getMileage_earned());
			st.setInt(4, dto.getDesigner_id());
			st.setInt(5, dto.getCustomer_id());
			st.setInt(6, dto.getService_id());
			st.setInt(7, dto.getReserve_id());
			

			int result = st.executeUpdate();
			message = result + "건 결제 생성 완료";

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}

		return message;
	}
	
	// 1. 프로시저 호출(결제가 완료된 건의 매출을 자동으로 등록하는 기능)
	public int insertSalesByPaymentId(int payment_id) {
		Connection conn = null;
		CallableStatement st = null;
		String sql = "{ call PROC_INSERT_SALES(?) }";

		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareCall(sql);
			st.setInt(1, payment_id);
			return st.executeUpdate();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return 0;
		} finally {
			DBUtil.dbDisconnect(conn, st, null);
		}
	}

}
