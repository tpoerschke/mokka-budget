package de.timkodiert.mokka.crud;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.domain.CategoryDTO;
import de.timkodiert.mokka.domain.FixedTurnoverDTO;
import de.timkodiert.mokka.domain.Reference;
import de.timkodiert.mokka.domain.UniqueTurnoverDTO;
import de.timkodiert.mokka.domain.UniqueTurnoverInformationDTO;
import de.timkodiert.mokka.domain.model.Account;
import de.timkodiert.mokka.domain.model.Category;
import de.timkodiert.mokka.domain.model.UniqueTurnover;
import de.timkodiert.mokka.domain.model.UniqueTurnoverInformation;

@Mapper
public interface UniqueTurnoverMapper {

    @Mapping(target = "fixedTurnover", source = "uniqueTurnover")
    UniqueTurnoverDTO uniqueTurnoverToUniqueTurnoverDto(UniqueTurnover uniqueTurnover);

    default Reference<FixedTurnoverDTO> mapFixedTurnover(UniqueTurnover uniqueTurnover) {
        return Optional.ofNullable(uniqueTurnover.getFixedTurnover())
                       .map(ft -> new Reference<>(FixedTurnoverDTO.class, ft.getId(), ft.getPosition()))
                       .orElse(null);
    }

    default @Nullable Reference<AccountDTO> mapAccount(@Nullable Account account) {
        return Optional.ofNullable(account)
                       .map(a -> new Reference<>(AccountDTO.class, a.getId(), a.getName()))
                       .orElse(null);
    }

    @Mapping(target = "category", source = "uniqueTurnoverInformation")
    UniqueTurnoverInformationDTO uniqueTurnoverInformationToUniqueTurnoverInformationDto(UniqueTurnoverInformation uniqueTurnoverInformation);

    default @Nullable Reference<CategoryDTO> mapCategory(UniqueTurnoverInformation uniqueTurnoverInformation) {
        Category category = uniqueTurnoverInformation.getCategory();
        if (category == null) {
            return null;
        }
        return new Reference<>(CategoryDTO.class, category.getId(), category.getName());
    }

    @Mapping(target = "accountTurnover", ignore = true)
    @Mapping(target = "fixedTurnover", expression = "java(referenceResolver.resolve(dto.getFixedTurnover()))")
    @Mapping(target = "account", expression = "java(referenceResolver.resolve(dto.getAccount()))")
    @Mapping(target = "targetAccount", expression = "java(referenceResolver.resolve(dto.getTargetAccount()))")
    void updateUniqueTurnover(UniqueTurnoverDTO dto, @MappingTarget UniqueTurnover uniqueTurnover, @Context ReferenceResolver referenceResolver);

    @Mapping(target = "category", expression = "java(referenceResolver.resolve(uniqueTurnoverInformationDTO.getCategory()))")
    UniqueTurnoverInformation uniqueTurnoverDTOToUniqueTurnover(UniqueTurnoverInformationDTO uniqueTurnoverInformationDTO, @Context ReferenceResolver referenceResolver);
}
