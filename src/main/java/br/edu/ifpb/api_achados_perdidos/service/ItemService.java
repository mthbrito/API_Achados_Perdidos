package br.edu.ifpb.api_achados_perdidos.service;

import br.edu.ifpb.api_achados_perdidos.dto.ItemRequest;
import br.edu.ifpb.api_achados_perdidos.dto.ItemResponse;
import br.edu.ifpb.api_achados_perdidos.exception.AcessoNegadoException;
import br.edu.ifpb.api_achados_perdidos.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.api_achados_perdidos.mapper.ItemMapper;
import br.edu.ifpb.api_achados_perdidos.model.Item;
import br.edu.ifpb.api_achados_perdidos.model.StatusItem;
import br.edu.ifpb.api_achados_perdidos.model.TipoItem;
import br.edu.ifpb.api_achados_perdidos.repository.ItemRepository;
import br.edu.ifpb.api_achados_perdidos.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository repository;
    private final UsuarioRepository usuarios;
    private final ArmazenamentoService armazenamento;

    @Transactional(readOnly = true)
    public List<ItemResponse> listar(TipoItem tipo, String categoria, String q) {
        String categoriaFiltro = vazioParaNulo(categoria);
        String busca = vazioParaNulo(q);
        return repository.filtrar(tipo, categoriaFiltro, busca)
                .stream()
                .map(ItemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse buscar(Long id) {
        return ItemMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public ItemResponse criar(ItemRequest request, Long idUsuario) {
        Item item = ItemMapper.toEntity(request);
        item.setDono(usuarios.getReferenceById(idUsuario));
        return ItemMapper.toResponse(repository.save(item));
    }

    @Transactional
    public ItemResponse atualizar(Long id, ItemRequest request, Long idUsuario) {
        Item existente = buscarDoUsuario(id, idUsuario);
        String imagemAntiga = existente.getImagemUrl();

        Item novo = ItemMapper.toEntity(request);
        novo.setId(existente.getId());
        novo.setDono(existente.getDono()); // sem isso o item perderia o dono ao editar
        novo.setStatus(existente.getStatus());
        if (novo.getData() == null) {
            novo.setData(existente.getData());
        }

        Item salvo = repository.save(novo);

        if (imagemAntiga != null && !imagemAntiga.equals(salvo.getImagemUrl())) {
            armazenamento.remover(imagemAntiga);
        }
        return ItemMapper.toResponse(salvo);
    }

    @Transactional
    public void excluir(Long id, Long idUsuario) {
        Item item = buscarDoUsuario(id, idUsuario);
        repository.delete(item);
        armazenamento.remover(item.getImagemUrl());
    }

    @Transactional
    public ItemResponse marcarDevolvido(Long id, Long idUsuario) {
        Item item = buscarDoUsuario(id, idUsuario);
        item.setStatus(StatusItem.DEVOLVIDO);
        return ItemMapper.toResponse(repository.save(item));
    }

    private Item buscarDoUsuario(Long id, Long idUsuario) {
        Item item = buscarEntidade(id);
        if (item.getDono() == null || !item.getDono().getId().equals(idUsuario)) {
            throw new AcessoNegadoException("Você não tem permissão para alterar este item");
        }
        return item;
    }

    private Item buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Item não encontrado: " + id));
    }

    private String vazioParaNulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
