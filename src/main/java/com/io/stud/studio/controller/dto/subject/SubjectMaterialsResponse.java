package com.io.stud.studio.controller.dto.subject;

import java.util.List;

public record SubjectMaterialsResponse(
        List<String> materialTypes,
        String textbookPublisher,
        String problemBookName,
        String printPageCount
) {
}
