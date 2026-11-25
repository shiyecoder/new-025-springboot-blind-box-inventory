package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/** 文件（sys_file）：统一上传记录，业务表只存 URL，便于清理与防盗链 */
@Data
@TableName("sys_file")
public class SysFile {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型 */
    private String bizType;

    /** 原始文件名 */
    private String originName;

    /** 存储路径（/uploads/xxx） */
    private String storagePath;

    /** 字节数 */
    private Long fileSize;

    /** MIME 类型 */
    private String mimeType;

    /** 上传人 */
    private Long uploaderId;

    /** 上传时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
