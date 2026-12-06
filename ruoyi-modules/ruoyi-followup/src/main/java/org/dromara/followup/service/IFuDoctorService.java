package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuDoctorBo;
import org.dromara.followup.domain.vo.FuDoctorVo;

import java.util.Collection;
import java.util.List;

/**
 * 医生Service接口
 *
 * @author followup
 */
public interface IFuDoctorService {

    /**
     * 查询医生
     *
     * @param id 主键
     * @return 医生
     */
    FuDoctorVo queryById(Long id);

    /**
     * 分页查询医生列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 医生分页列表
     */
    PageResult<FuDoctorVo> queryPageList(FuDoctorBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的医生列表
     *
     * @param bo 查询条件
     * @return 医生列表
     */
    List<FuDoctorVo> queryList(FuDoctorBo bo);

    /**
     * 新增医生
     *
     * @param bo 医生
     * @return 是否新增成功
     */
    Boolean insertByBo(FuDoctorBo bo);

    /**
     * 修改医生
     *
     * @param bo 医生
     * @return 是否修改成功
     */
    Boolean updateByBo(FuDoctorBo bo);

    /**
     * 校验并批量删除医生信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
