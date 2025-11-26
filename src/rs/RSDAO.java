package rs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import reservation.ReservationDTO;
import util.DBUtil;

public class RSDAO {
	
	// 여러개의 시술 insert
	public String RS_insert(RSDTO rsDTO) {
		Connection conn = null;
		PreparedStatement st = null;
		String message = null;

		String sql = """
				INSERT INTO RESERVATION_SERVICE
				(RS_ID, RESERVE_ID, SERVICE_ID, BASE_PRICE, EXTRA_PRICE, FINAL_PRICE) 
				VALUES (SEQ_RS_ID.NEXTVAL, ?, ?, ?, ?, ?)
				""";
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			
			st.setInt(1, rsDTO.getReserveId());
			st.setInt(2, rsDTO.getServiceId());
			st.setInt(3, rsDTO.getBasePrice());
			st.setInt(4, rsDTO.getExtraPrice());
			st.setInt(5, rsDTO.getFinalPrice());
			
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
	
	// 총 시술 금액 계산, res_Id로 select RS 테이블
	public List<RSDTO> selectByReserveId(Integer res_id){
		Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        String message = null;

        String sql = "SELECT * FROM RESERVATION_SERVICE WHERE RESERVE_ID = ?";
        List<RSDTO> rs_list = new ArrayList<>();
        
        try {
            conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			
			st.setInt(1, res_id);
			rs = st.executeQuery(); // SELECT
			// 결과를 RSDTO 객체로 변환해 리스트에 저장
			while(rs.next()) {
				// rs를 RSDTO로 변환
				RSDTO rsDTO = makeRS(rs);
				rs_list.add(rsDTO);
			}
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
        return rs_list;
		
	}

	private RSDTO makeRS(ResultSet rs) throws SQLException {
		RSDTO rsDTO = new RSDTO();
		rsDTO.setRsId(rs.getInt("RS_ID"));
		rsDTO.setReserveId(rs.getInt("RESERVE_ID"));
		rsDTO.setServiceId(rs.getInt("SERVICE_ID"));
		rsDTO.setBasePrice(rs.getInt("BASE_PRICE"));
		rsDTO.setExtraPrice(rs.getInt("EXTRA_PRICE"));
		rsDTO.setFinalPrice(rs.getInt("FINAL_PRICE"));
		
		return rsDTO;
	}
	
}
