package com.io.stud.studio.subject.dto;

public record UploadedImageResponse(
        Long imageId,
        String imageType,
        String fileUrl,
        boolean aiAnalyzed
) {
}
