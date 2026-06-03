package com.pedidos.estoque.api.presentation.controller;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.pedidos.estoque.api.application.dto.CargaPedidoDto;
import com.pedidos.estoque.api.application.usecase.ProcessadorCargaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;

@RestController
@RequestMapping("/api/importacao")
@RequiredArgsConstructor
public class ImportacaoController {

    private final ProcessadorCargaUseCase cargaUseCase;

    @PostMapping(value = "/marketplaces", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> importarCsvMarketplace(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Por favor, envie um arquivo CSV válido.");
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            CsvToBean<CargaPedidoDto> csvToBean = new CsvToBeanBuilder<CargaPedidoDto>(reader)
                    .withType(CargaPedidoDto.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withSeparator(',')
                    .build();

            List<CargaPedidoDto> linhas = csvToBean.parse();
            cargaUseCase.processarArquivo(linhas);

            return ResponseEntity.ok("Arquivo processado com sucesso! Linhas lidas: " + linhas.size());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao processar o arquivo: " + e.getMessage());
        }
    }
}