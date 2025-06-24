package com.dpline.api.service;

public interface ProjectUserRelationService {

    /**
     * 检查在项目中的角色
     * @return
     */
    public boolean projectAdmin(long userCode,long projectCode);

    public boolean projectAccess(long userCode, long projectCode);
}
