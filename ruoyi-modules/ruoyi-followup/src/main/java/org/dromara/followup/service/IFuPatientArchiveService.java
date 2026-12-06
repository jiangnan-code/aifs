package org.dromara.followup.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.followup.domain.bo.FuPatientArchiveBo;
import org.dromara.followup.domain.vo.FuPatientArchiveVo;

import java.util.Collection;
import java.util.List;

/**
 * 健康档案Service接口
 *
 * @author followup
 */
public interface IFuPatientArchiveService {

    /**
     * 查询健康档案
     *
     * @param id 主键
     * @return 健康档案
     */
    FuPatientArchiveVo queryById(Long id);

    /**
     * 分页查询健康档案列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 健康档案分页列表
     */
    PageResult<FuPatientArchiveVo> queryPageList(FuPatientArchiveBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的健康档案列表
     *
     * @param bo 查询条件
     * @return 健康档案列表
     */
    List<FuPatientArchiveVo> queryList(FuPatientArchiveBo bo);

    /**
     * 新增健康档案
     *
     * @param bo 健康档案
     * @return 是否新增成功
     */
    Boolean insertByBo(FuPatientArchiveBo bo);

    /**
     * 修改健康档案
     *
     * @param bo 健康档案
     * @return 是否修改成功
     */
    Boolean updateByBo(FuPatientArchiveBo bo);

    /**
     * 校验并批量删除健康档案信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 查询患者健康档案（平台层唯一）
     */
    FuPatientArchiveVo queryByPatient(Long patientId);

    /**
     * 保存患者健康档案（不存在新增，存在修改）
     */
    void saveByPatient(FuPatientArchiveBo bo);
}
