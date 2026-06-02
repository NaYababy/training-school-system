package org.yu.gen.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.yu.common.mybatis.core.mapper.BaseMapperPlus;
import org.yu.gen.domain.GenTableColumn;

/**
 * 业务字段 数据层
 *
 * @author Lion Li
 */
@InterceptorIgnore(dataPermission = "true", tenantLine = "true")
public interface GenTableColumnMapper extends BaseMapperPlus<GenTableColumn, GenTableColumn> {

}
