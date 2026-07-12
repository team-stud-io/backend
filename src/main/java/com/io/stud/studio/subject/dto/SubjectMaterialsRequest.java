package com.io.stud.studio.subject.dto;

import java.util.List;

public record SubjectMaterialsRequest(
        List<String> materialTypes,
        String textbookPublisher,
        String problemBookName,
        String printPageCount
) {
}
