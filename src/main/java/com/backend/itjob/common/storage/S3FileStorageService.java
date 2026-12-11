package com.backend.itjob.common.storage;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class S3FileStorageService {

    private static final long MAX_AVATAR_SIZE = 5L * 1024 * 1024;
    private static final long MAX_CV_SIZE = 10L * 1024 * 1024;
    private static final int PRESIGNED_URL_MINUTES = 10;
    private static final Set<String> AVATAR_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> CV_EXTENSIONS = Set.of("pdf", "doc", "docx");

    @Value("${aws.s3.bucket-name:it-job}")
    private String bucketName;

    @Value("${aws.access-key-id:}")
    private String accessKeyId;

    @Value("${aws.secret-access-key:}")
    private String secretAccessKey;

    @Value("${aws.region:ap-southeast-1}")
    private String region;

    private S3Client s3Client;
    private S3Presigner presigner;

    @PostConstruct
    private void initializeAmazon() {
        if (accessKeyId == null || accessKeyId.isBlank() || secretAccessKey == null || secretAccessKey.isBlank()) {
            log.warn("AWS credentials are not configured; S3 operations will be unavailable until configured.");
            return;
        }
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKeyId, secretAccessKey);
        StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(credentials);

        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider)
                .build();
        this.presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider)
                .build();
    }

    private void ensureConfigured() {
        if (s3Client == null || presigner == null) {
            throw new IllegalStateException("AWS S3 credentials are not configured");
        }
    }

    /** Upload avatar/logo and return only the S3 object key for database storage. */
    public String storeAvatarKey(MultipartFile file) throws IOException {
        ensureConfigured();
        validateAvatar(file);

        String extension = extensionOf(file.getOriginalFilename());
        String key = "profile/avatars/" + UUID.randomUUID() + "." + extension;

        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
            s3Client.putObject(request, RequestBody.fromInputStream(inputStream, file.getSize()));
            return key;
        } catch (S3Exception exception) {
            log.error("Failed to upload avatar to S3: key={}", key, exception);
            throw new IOException("Unable to upload avatar", exception);
        }
    }

    /** Compatibility alias for avatar/logo upload returning an S3 key. */
    @Deprecated
    public String storeFile(MultipartFile file) throws IOException {
        return storeAvatarKey(file);
    }

    /** Upload PDF/DOC/DOCX CV and return only the S3 object key. */
    public String storeFileKey(MultipartFile file) throws IOException {
        ensureConfigured();
        validateCv(file);

        String extension = extensionOf(file.getOriginalFilename());
        String key = "cv/files/" + UUID.randomUUID() + "." + extension;

        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
            s3Client.putObject(request, RequestBody.fromInputStream(inputStream, file.getSize()));
            return key;
        } catch (S3Exception exception) {
            log.error("Failed to upload CV to S3: key={}", key, exception);
            throw new IOException("Unable to upload CV", exception);
        }
    }

    /** Stores a generated online-CV PDF and returns only its S3 object key. */
    public String storeGeneratedPdfKey(Long studentId, Long cvId, byte[] pdfBytes) throws IOException {
        ensureConfigured();
        if (studentId == null || cvId == null || pdfBytes == null || pdfBytes.length == 0) {
            throw new IOException("Generated PDF must not be empty");
        }
        if (pdfBytes.length > MAX_CV_SIZE) {
            throw new IOException("Generated PDF must not exceed 10 MB");
        }

        String key = "cv/online/" + studentId + "/" + cvId + "-" + UUID.randomUUID() + ".pdf";
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType("application/pdf")
                    .contentLength((long) pdfBytes.length)
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(pdfBytes));
            return key;
        } catch (S3Exception exception) {
            log.error("Failed to upload generated online CV PDF: key={}", key, exception);
            throw new IOException("Unable to upload generated CV PDF", exception);
        }
    }

    /** Compatibility method returning an S3 key for CV uploads. */
    @Deprecated
    public String storeFile(MultipartFile file, String ignoredFolderPath) throws IOException {
        return storeFileKey(file);
    }

    /** Creates a short-lived presigned URL from a stored S3 key. */
    public String presignedUrl(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        if (presigner == null) {
            return key;
        }

        String objectKey = extractKey(key);
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(PRESIGNED_URL_MINUTES))
                .getObjectRequest(builder -> builder.bucket(bucketName).key(objectKey).build())
                .build();
        return presigner.presignGetObject(request).url().toExternalForm();
    }

    public void deleteFile(String keyOrUrl) {
        if (keyOrUrl == null || keyOrUrl.isBlank() || s3Client == null) {
            return;
        }
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(extractKey(keyOrUrl))
                    .build());
        } catch (S3Exception exception) {
            log.warn("Unable to delete S3 object: {}", keyOrUrl, exception);
        }
    }

    private void validateAvatar(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("Avatar file must not be empty");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new IOException("Avatar file must not exceed 5 MB");
        }

        String extension = extensionOf(file.getOriginalFilename());
        if (!AVATAR_EXTENSIONS.contains(extension)) {
            throw new IOException("Avatar must be JPG, JPEG, PNG or WEBP");
        }
    }

    private void validateCv(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("CV file must not be empty");
        }
        if (file.getSize() > MAX_CV_SIZE) {
            throw new IOException("CV file must not exceed 10 MB");
        }

        String extension = extensionOf(file.getOriginalFilename());
        if (!CV_EXTENSIONS.contains(extension)) {
            throw new IOException("CV must be PDF, DOC or DOCX");
        }
    }

    private String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String extractKey(String keyOrUrl) {
        try {
            URI uri = URI.create(keyOrUrl);
            if (uri.getScheme() == null || uri.getPath() == null) {
                return keyOrUrl;
            }
            return uri.getPath().replaceFirst("^/", "");
        } catch (IllegalArgumentException exception) {
            return keyOrUrl;
        }
    }
}
