package designer;

import java.util.List;

public class DesignerService {
	
	DesignerDAO desDAO = new DesignerDAO();
	
	// 디자이너 선택 (디자이너 ID로 조회)
	public DesignerDTO selectDesigner(Integer id) {
		return desDAO.designer_selectById(id);
	}
	
	// 디자이너 전체 조회
	public List<DesignerDTO> designer_selectAll(){
		return desDAO.designer_selectAll();
	}
	
	// 디자이너 테이블을 관리자로 사용
	public DesignerDTO admin_login(String des_name, String des_pw) {
		return desDAO.admin_login(des_name, des_pw);
	}
}
