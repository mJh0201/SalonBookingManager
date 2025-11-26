package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import designer.DesignerDTO;
import util.DBUtil;

public class ServiceDAO {
	
	// 1. 전체 서비스 목록 조회
	public List<ServiceDTO> service_selectAll(){
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM SERVICES ORDER BY SERVICE_ID";
		
		List<ServiceDTO> service_list = new ArrayList<>();
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			rs = st.executeQuery(sql);
			
			while(rs.next()) {
				service_list.add(makeService(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		return service_list;
	}
	
	// 2. 서비스 ID로 조회
	public ServiceDTO service_selectById(int service_id) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM SERVICES WHERE SERVICE_ID = ?";
		
		ServiceDTO ser_dto = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, service_id);
			rs = st.executeQuery();
			while(rs.next()) {
				ser_dto = makeService(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return ser_dto;
	}
	
	// select 할때마다 DesignerDTO 생성하는 로직
	// DB컬럼 이름과 정확히 일치해야함
		private ServiceDTO makeService(ResultSet rs) throws SQLException {
			ServiceDTO ser = new ServiceDTO();
			ser.setService_id(rs.getInt("SERVICE_ID"));
			ser.setService_type(rs.getString("SERVICE_TYPE"));
			ser.setService_time(rs.getInt("SERVICE_TIME"));
			ser.setService_price(rs.getInt("SERVICE_PRICE"));
			return ser;
		}
		
		// 테스트용 메인
		public static void main(String[] args) {
			ServiceDAO dao = new ServiceDAO();
			ServiceDTO dto = new ServiceDTO();

			System.out.println("전체 조회 테스트");
			dao.service_selectAll().forEach(System.out::println);
		}

}
