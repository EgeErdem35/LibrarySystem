package com.ege.librarysystem.mapper;

import com.ege.librarysystem.dto.response.LoanResponse;
import com.ege.librarysystem.entity.Loan;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {BookMapper.class, UserMapper.class})
public interface LoanMapper {

    LoanResponse toResponse(Loan loan);
}
