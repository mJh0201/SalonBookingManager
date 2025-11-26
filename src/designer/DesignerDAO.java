package designer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.DBUtil;

public class DesignerDAO {
	
	// 1. 전체 디자이너 목록 조회
	public List<DesignerDTO> designer_selectAll(){
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM DESIGNERS ORDER BY DESIGNER_ID";
		
		List<DesignerDTO> designer_list = new ArrayList<>();
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			rs = st.executeQuery(sql);
			
			while(rs.next()) {
				designer_list.add(makeDesigner(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		return designer_list;
	}
	
	// 2.디자이너 ID로 조회
	public DesignerDTO designer_selectById(int designer_id) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		
		String sql = "SELECT * FROM DESIGNERS WHERE DESIGNER_ID = ?";
		
		DesignerDTO des_dto = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(sql);
			st.setInt(1, designer_id);
			rs = st.executeQuery();
			while(rs.next()) {
				des_dto = makeDesigner(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.dbDisconnect(conn, st, rs);
		}
		
		return des_dto;
	}
	
	// select 할때마다 DesignerDTO 생성하는 로직
	// DB컬럼 이름과 정확히 일치해야함
		private DesignerDTO makeDesigner(ResultSet rs) throws SQLException {
			DesignerDTO des = new DesignerDTO();
			des.setDesigner_id(rs.getInt("DESIGNER_ID"));
			des.setDesigner_name(rs.getString("DESIGNER_NAME"));
			des.setDesigner_rank(rs.getString("DESIGNER_RANK"));
			des.setExtra_charge(rs.getInt("EXTRA_CHARGE"));
			des.setDesigner_pw(rs.getString("DESIGNER_PW"));
			return des;
		}
		
		// login
		public DesignerDTO admin_login(String des_name, String des_pw) {
			Connection conn = null;
			PreparedStatement st = null;
			ResultSet rs = null;
			
			DesignerDTO desDTO = null;
			
			String sql = "SELECT * FROM DESIGNERS WHERE DESIGNER_NAME = ? AND DESIGNER_PW = ?";

			try {
				conn = DBUtil.dbConnect();
				st = conn.prepareStatement(sql);
				st.setString(1, des_name);
				st.setString(2, des_pw);
				rs = st.executeQuery();
				while(rs.next()) {
					desDTO = makeDesigner(rs);
				}
			} catch (SQLException e) {
				e.printStackTrace();
				return null;
			} finally {
				DBUtil.dbDisconnect(conn, st, rs);
			}
			return desDTO;
		}
		
		/*
		// 테스트용 메인
		public static void main(String[] args) {
			DesignerDAO dao = new DesignerDAO();
			DesignerDTO dto = new DesignerDTO();

			System.out.println("전체 조회 테스트");
			dao.designer_selectAll().forEach(System.out::println);
		}
	*/
}
