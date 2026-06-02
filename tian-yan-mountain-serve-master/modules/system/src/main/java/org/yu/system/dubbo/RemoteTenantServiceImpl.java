package org.yu.system.dubbo;

import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.yu.common.core.utils.MapstructUtils;
import org.yu.system.api.RemoteTenantService;
import org.yu.system.api.domain.vo.RemoteTenantVo;
import org.yu.system.domain.bo.SysTenantBo;
import org.yu.system.domain.vo.SysTenantVo;
import org.yu.system.service.ISysTenantService;
import org.springframework.stereotype.Service;
import org.yu.system.domain.convert.SysTenantVoConvert;

import java.util.List;

/**
 * @author zhujie
 */
@RequiredArgsConstructor
@Service
@DubboService
public class RemoteTenantServiceImpl implements RemoteTenantService {

    private final ISysTenantService tenantService;

    /**
     * 根据租户id获取租户详情
     *
     * @see SysTenantVoConvert
     */
    @Override
    public RemoteTenantVo queryByTenantId(String tenantId) {
        SysTenantVo vo = tenantService.queryByTenantId(tenantId);
        return MapstructUtils.convert(vo, RemoteTenantVo.class);
    }

    /**
     * 获取租户列表
     */
    @Override
    public List<RemoteTenantVo> queryList() {
        List<SysTenantVo> list = tenantService.queryList(new SysTenantBo());
        return MapstructUtils.convert(list, RemoteTenantVo.class);
    }

}
