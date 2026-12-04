package io.github.jefersonrodrigal.checkouttransparente.presentation.controllers.identificationtypes;

import io.github.jefersonrodrigal.checkouttransparente.presentation.docs.ApiTags;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.identificationtypes.ListIdentificationTypesUseCase;
import io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.IdentificationTypeDtoMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.IdentificationTypeResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = ApiTags.IDENTIFICATION_TYPES)
@RestController
@RequestMapping("/api/v1")
public class IdentificationTypeController {

    private final ListIdentificationTypesUseCase listIdentificationTypes;

    public IdentificationTypeController(ListIdentificationTypesUseCase listIdentificationTypes) {
        this.listIdentificationTypes = listIdentificationTypes;
    }

    /**
     * Lista os tipos de documento aceitos no país da conta do MP_ACCESS_TOKEN
     * (GET /v1/identification_types do Mercado Pago), ex.: CPF e CNPJ, com o tamanho mínimo e máximo do número.
     */
    @Operation(summary = "Listar tipos de documento",
            description = "Tipos de documento aceitos no país da conta (ex.: CPF e CNPJ), com o tamanho mínimo e máximo do número. O id vai em payer.identification.type.")
    @GetMapping("/identification-types")
    public ResponseEntity<List<IdentificationTypeResponseDTO>> listIdentificationTypes() {
        return ResponseEntity.ok(IdentificationTypeDtoMapper.toResponse(listIdentificationTypes.execute()));
    }
}
