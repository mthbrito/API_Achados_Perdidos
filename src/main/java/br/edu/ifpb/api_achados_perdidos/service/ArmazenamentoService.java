package br.edu.ifpb.api_achados_perdidos.service;

import br.edu.ifpb.api_achados_perdidos.dto.UploadResponse;
import br.edu.ifpb.api_achados_perdidos.exception.ArquivoInvalidoException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ArmazenamentoService {

    private static final Map<String, String> TIPOS_PERMITIDOS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    @Getter
    private final Path pasta;

    public ArmazenamentoService(@Value("${app.upload-dir:uploads}") String diretorio) {
        this.pasta = Path.of(diretorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar a pasta de upload", e);
        }
    }

    public UploadResponse salvar(MultipartFile arquivo) {
        String extensao = extensaoValida(arquivo);
        String nome = UUID.randomUUID() + extensao;
        gravar(arquivo, nome);
        return new UploadResponse(montarUrl(nome));
    }

    public void remover(String imagemUrl) {
        if (imagemUrl == null || imagemUrl.isBlank()) return;

        String nome = imagemUrl.substring(imagemUrl.lastIndexOf('/') + 1);
        Path arquivo = pasta.resolve(nome).normalize();
        if (!arquivo.startsWith(pasta)) return;

        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            log.warn("Não foi possível remover a imagem {}", arquivo, e);
        }
    }

    private String extensaoValida(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ArquivoInvalidoException("Arquivo vazio");
        }
        String extensao = TIPOS_PERMITIDOS.get(arquivo.getContentType());
        if (extensao == null) {
            throw new ArquivoInvalidoException("Formato não suportado. Use JPG, PNG ou WEBP");
        }
        return extensao;
    }

    private void gravar(MultipartFile arquivo, String nome) {
        try {
            Files.copy(arquivo.getInputStream(), pasta.resolve(nome));
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao salvar a imagem", e);
        }
    }

    private String montarUrl(String nome) {
        return "/imagens/" + nome;
    }
}