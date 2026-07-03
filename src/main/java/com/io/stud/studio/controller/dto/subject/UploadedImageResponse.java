package com.io.stud.studio.controller.dto.subject;

public record UploadedImageResponse(
        Long imageId,
        String imageType,
        String fileUrl,
        boolean aiAnalyzed
) {
}
