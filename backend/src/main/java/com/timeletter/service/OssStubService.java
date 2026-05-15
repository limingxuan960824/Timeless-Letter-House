package com.timeletter.service;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OssStubService {

    /** 模拟删除 OSS：仅记录日志，接入阿里云 OSS 后在此实现真实删除 */
    public void deleteRemoteImages(List<String> urls) {
        if (urls == null) {
            return;
        }
        for (String u : urls) {
            if (u != null && (u.startsWith("http://") || u.startsWith("https://"))) {
                log.info("[OSS-Stub] would delete object: {}", u);
            }
        }
    }
}
