package service;

import java.util.List;

public class ServiceService {
	
	ServiceDAO serDAO = new ServiceDAO();
	
	// 시술 선택(시술 ID로 조회)
	public ServiceDTO selectService(Integer id) {
		return serDAO.service_selectById(id);
	}
	
	// 시술 전체 조회
	public List<ServiceDTO> service_selectAll(){
		return serDAO.service_selectAll();
	}

}
