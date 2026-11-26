package com.ruoyi.education.assignment.support;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.ServiceException;

/**
 * 作业附件的一致性校验。
 *
 * <p>背景：{@code edu_submission.attachment_url} 只存 URL，文件本体在
 * {@code ruoyi.profile} 目录里（本地是 {@code .local/upload}，不进版本库）。
 * 换机器或重克隆仓库后，库里的链接会变成死链而无从发现。</p>
 *
 * <p>本类做两件事：</p>
 * <ol>
 *   <li>{@link #inspect(String)} 在提交时校验文件确实存在，并给出字节数与 SHA-256；</li>
 *   <li>{@link #isAvailable(String)} 在读取时判断文件是否还在，供前端显示“附件缺失”。</li>
 * </ol>
 *
 * <p>只接受本站上传返回的 {@code /profile/...} 路径与 http(s) 外链；
 * 其它形式一律拒绝，避免通过 {@code ../} 读取上传目录之外的文件。</p>
 *
 * @author ruoyi-education
 */
@Component
public class AttachmentGuard
{
    /** 若依上传资源的 URL 前缀（见 Constants.RESOURCE_PREFIX） */
    private static final String RESOURCE_PREFIX = "/profile";

    /** 允许的最长相对路径深度，防止异常路径 */
    private static final int MAX_SEGMENTS = 10;

    /**
     * 提交时校验附件，返回落库用的元数据。
     *
     * @param attachmentUrl 前端提交的附件地址，可为空
     * @return 元数据；无附件或外链时返回 {@code null} 或不含校验值的实例
     */
    public AttachmentMeta inspect(String attachmentUrl)
    {
        if (attachmentUrl == null || attachmentUrl.trim().isEmpty())
        {
            return null;
        }
        String url = attachmentUrl.trim();
        if (isExternal(url))
        {
            // 外链由使用者自负其责：不落库大小与摘要，读取时也不做缺失判定
            return AttachmentMeta.external();
        }
        Path path = resolve(url);
        if (path == null || !Files.isRegularFile(path))
        {
            throw new ServiceException("附件不存在或已失效，请重新上传");
        }
        try
        {
            long size = Files.size(path);
            return new AttachmentMeta(size, sha256(path));
        }
        catch (IOException ex)
        {
            throw new ServiceException("附件读取失败，请重新上传");
        }
    }

    /**
     * 读取时判断附件是否仍然可用。
     *
     * @param attachmentUrl 附件地址
     * @return true 表示文件存在；外链与空值返回 true（不做本地判定，避免误报）
     */
    public boolean isAvailable(String attachmentUrl)
    {
        if (attachmentUrl == null || attachmentUrl.trim().isEmpty())
        {
            return true;
        }
        String url = attachmentUrl.trim();
        if (isExternal(url))
        {
            return true;
        }
        Path path = resolve(url);
        return path != null && Files.isRegularFile(path);
    }

    /**
     * 把 {@code /profile/upload/...} 映射到 {@code ruoyi.profile} 目录下的真实路径。
     *
     * @param url 附件地址
     * @return 真实路径；地址非法时返回 null
     */
    private Path resolve(String url)
    {
        String relative = url;
        if (relative.startsWith(RESOURCE_PREFIX))
        {
            relative = relative.substring(RESOURCE_PREFIX.length());
        }
        else if (!relative.startsWith("upload/") && !relative.startsWith("/upload/"))
        {
            return null;
        }
        if (relative.split("[/\\\\]").length > MAX_SEGMENTS)
        {
            return null;
        }
        String profile = RuoYiConfig.getProfile();
        if (profile == null || profile.trim().isEmpty())
        {
            return null;
        }
        try
        {
            Path root = Paths.get(profile).toAbsolutePath().normalize();
            String cleaned = relative.startsWith("/") ? relative.substring(1) : relative;
            Path target = root.resolve(cleaned).normalize();
            // 逃逸检查：必须仍在 profile 目录内
            return target.startsWith(root) ? target : null;
        }
        catch (RuntimeException ex)
        {
            return null;
        }
    }

    private static boolean isExternal(String url)
    {
        String lower = url.toLowerCase();
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private static String sha256(Path path) throws IOException
    {
        MessageDigest digest;
        try
        {
            digest = MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException ex)
        {
            throw new IOException("SHA-256 不可用", ex);
        }
        try (InputStream input = Files.newInputStream(path))
        {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1)
            {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder builder = new StringBuilder(64);
        for (byte b : digest.digest())
        {
            builder.append(Character.forDigit((b >> 4) & 0xF, 16));
            builder.append(Character.forDigit(b & 0xF, 16));
        }
        return builder.toString();
    }

    /**
     * 附件元数据（提交时写入 edu_submission）。
     */
    public static final class AttachmentMeta
    {
        private final Long size;

        private final String sha256;

        AttachmentMeta(Long size, String sha256)
        {
            this.size = size;
            this.sha256 = sha256;
        }

        static AttachmentMeta external()
        {
            return new AttachmentMeta(null, null);
        }

        public Long getSize()
        {
            return size;
        }

        public String getSha256()
        {
            return sha256;
        }
    }
}
