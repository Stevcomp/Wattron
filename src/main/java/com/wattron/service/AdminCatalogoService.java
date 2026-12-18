package com.wattron.service;

import com.wattron.dto.CategoriaForm;
import com.wattron.dto.EquipamentoForm;
import com.wattron.model.Categoria;
import com.wattron.model.Equipamento;
import com.wattron.repository.CategoriaRepository;
import com.wattron.repository.EquipamentoRepository;
import java.text.Normalizer;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCatalogoService {
    private final CategoriaRepository categorias;
    private final EquipamentoRepository equipamentos;

    public AdminCatalogoService(CategoriaRepository categorias, EquipamentoRepository equipamentos) {
        this.categorias = categorias;
        this.equipamentos = equipamentos;
    }

    @Transactional(readOnly = true)
    public java.util.List<Categoria> listarCategorias() {
        return categorias.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public java.util.List<Equipamento> listarEquipamentos() {
        return equipamentos.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Categoria obterCategoria(Long id) {
        return categorias.findById(id).orElseThrow(() -> naoEncontrado("Categoria"));
    }

    @Transactional(readOnly = true)
    public Equipamento obterEquipamento(Long id) {
        return equipamentos.findById(id).orElseThrow(() -> naoEncontrado("Equipamento"));
    }

    @Transactional
    public Categoria salvarCategoria(Long id, CategoriaForm form) {
        String nome = form.getNome().trim();
        String slug = gerarSlug(nome);
        boolean duplicada = id == null
                ? categorias.existsByNomeIgnoreCase(nome) || categorias.existsBySlugIgnoreCase(slug)
                : categorias.existsByNomeIgnoreCaseAndIdNot(nome, id) || categorias.existsBySlugIgnoreCaseAndIdNot(slug, id);
        if (duplicada) throw new IllegalArgumentException("J\u00e1 existe uma categoria com esse nome.");
        String descricao = form.getDescricao() == null || form.getDescricao().isBlank() ? null : form.getDescricao().trim();
        if (id == null) return categorias.save(new Categoria(nome, slug, descricao));
        var categoria = categorias.findById(id).orElseThrow(() -> naoEncontrado("Categoria"));
        categoria.atualizar(nome, slug, descricao);
        return categoria;
    }

    @Transactional
    public Categoria alterarStatusCategoria(Long id) {
        var categoria = categorias.findById(id).orElseThrow(() -> naoEncontrado("Categoria"));
        categoria.definirAtiva(!categoria.isAtiva());
        return categoria;
    }

    @Transactional
    public Equipamento salvarEquipamento(Long id, EquipamentoForm form) {
        var categoria = categorias.findById(form.getCategoriaId()).orElseThrow(() -> new IllegalArgumentException("Selecione uma categoria v\u00e1lida."));
        if (!categoria.isAtiva()) throw new IllegalArgumentException("Selecione uma categoria ativa.");
        String imagemUrl = form.getImagemUrl() == null || form.getImagemUrl().isBlank() ? null : form.getImagemUrl().trim();
        String descricao = form.getDescricao().trim();
        if (id == null) {
            var equipamento = new Equipamento(categoria, form.getNome().trim(), form.getMarca().trim(),
                    form.getModelo().trim(), descricao, form.getValorDiaria(), form.getQuantidadeTotal());
            equipamento.definirImagemUrl(imagemUrl);
            return equipamentos.save(equipamento);
        }
        var equipamento = equipamentos.findById(id).orElseThrow(() -> naoEncontrado("Equipamento"));
        equipamento.atualizar(categoria, form.getNome().trim(), form.getMarca().trim(), form.getModelo().trim(),
                descricao, imagemUrl, form.getValorDiaria(), form.getQuantidadeTotal());
        return equipamento;
    }

    @Transactional
    public Equipamento alterarStatusEquipamento(Long id) {
        var equipamento = equipamentos.findById(id).orElseThrow(() -> naoEncontrado("Equipamento"));
        equipamento.definirAtivo(!equipamento.isAtivo());
        return equipamento;
    }

    private String gerarSlug(String nome) {
        String slug = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (slug.isBlank() || slug.length() > 90) throw new IllegalArgumentException("O nome n\u00e3o forma uma categoria v\u00e1lida.");
        return slug;
    }

    private IllegalArgumentException naoEncontrado(String recurso) {
        return new IllegalArgumentException(recurso + " n\u00e3o encontrado.");
    }
}
