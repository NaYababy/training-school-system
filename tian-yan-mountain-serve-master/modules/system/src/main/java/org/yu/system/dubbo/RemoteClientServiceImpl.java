package org.yu.system.dubbo;

import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.yu.common.core.utils.MapstructUtils;
import org.yu.system.api.RemoteClientService;
import org.yu.system.api.domain.vo.RemoteClientVo;
import org.yu.system.domain.vo.SysClientVo;
import org.yu.system.service.ISysClientService;
import org.springframework.stereotype.Service;
import org.yu.system.domain.convert.SysClientVoConvert;

/**
 * 客户端服务
 *
 * @author Michelle.Chung
 */
@RequiredArgsConstructor
@Service
@DubboService
public class RemoteClientServiceImpl implements RemoteClientService {

    private final ISysClientService sysClientService;

    /**
     * 根据客户端id获取客户端详情
     *
     * @see SysClientVoConvert
     */
    @Override
    public RemoteClientVo queryByClientId(String clientId) {
        SysClientVo vo = sysClientService.queryByClientId(clientId);
        return MapstructUtils.convert(vo, RemoteClientVo.class);
    }

}
