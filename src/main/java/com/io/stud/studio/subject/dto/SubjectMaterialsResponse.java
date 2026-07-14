package com.io.stud.studio.subject.dto;

import java.util.List;

public record SubjectMaterialsResponse(
        List<String> materialTypes,
        String textbookPublisher,
        String problemBookName,
        String printPageCount
) {
}
