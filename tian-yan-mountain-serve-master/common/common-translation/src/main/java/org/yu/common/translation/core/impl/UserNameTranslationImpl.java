package org.yu.common.translation.core.impl;

import cn.hutool.core.convert.Convert;
import org.yu.common.core.constant.CacheNames;
import org.yu.common.core.utils.StringUtils;
import org.yu.common.redis.utils.CacheUtils;
import org.yu.common.translation.annotation.TranslationType;
import org.yu.common.translation.constant.TransConstant;
import org.yu.common.translation.core.TranslationInterface;
import org.yu.system.api.RemoteUserService;
import lombok.AllArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;

/**
 * 用户名翻译实现
 *
 * @author Lion Li
 */
@AllArgsConstructor
@TranslationType(type = TransConstant.USER_ID_TO_NAME)
public class UserNameTranslationImpl implements TranslationInterface<String> {

    @DubboReference
    private RemoteUserService remoteUserService;

    @Override
    public String translation(Object key, String other) {
        Long userId = Convert.toLong(key);
        String username = CacheUtils.get(CacheNames.SYS_USER_NAME, userId);
        if (StringUtils.isNotBlank(username)) {
            return username;
        }
        return remoteUserService.selectUserNameById(userId);
    }
}
