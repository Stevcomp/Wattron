package com.wattron.service;

import com.wattron.dto.ChamadoForm;
import com.wattron.model.Chamado;
import com.wattron.model.RespostaChamado;
import com.wattron.repository.ChamadoRepository;
import com.wattron.repository.ClienteRepository;
import com.wattron.repository.EquipamentoRepository;
import com.wattron.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChamadoService {
    private final ChamadoRepository chamados;
    private final ClienteRepository clientes;
    private final UsuarioRepository usuarios;
    private final EquipamentoRepository equipamentos;

    public ChamadoService(ChamadoRepository chamados, ClienteRepository clientes,
                          UsuarioRepository usuarios, EquipamentoRepository equipamentos) {
        this.chamados = chamados;
        this.clientes = clientes;
        this.usuarios = usuarios;
        this.equipamentos = equipamentos;
    }

    @Transactional
    public Chamado abrir(String emailCliente, ChamadoForm form) {
        var cliente = clientes.findByUsuario_EmailIgnoreCase(emailCliente)
                .orElseThrow(() -> new IllegalStateException("O perfil de cliente não está disponível."));
        var equipamento = form.getEquipamentoId() == null ? null
                : equipamentos.findByIdAndAtivoTrue(form.getEquipamentoId())
                    .orElseThrow(() -> new IllegalArgumentException("Selecione um equipamento ativo."));
        return chamados.save(new Chamado(cliente, equipamento, form.getAssunto().trim(), form.getDescricao().trim()));
    }

    @Transactional
    public Chamado responderCliente(String emailCliente, Long chamadoId, String mensagem) {
        var chamado = chamados.findByIdAndCliente_Usuario_EmailIgnoreCase(chamadoId, emailCliente)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Chamado não encontrado."));
        if (chamado.getStatus() == com.wattron.model.StatusChamado.ENCERRADO) {
            throw new OrcamentoIndisponivelException("Este chamado está encerrado.");
        }
        var autor = usuarios.findByEmailIgnoreCase(emailCliente)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Usuário não encontrado."));
        chamado.adicionarResposta(new RespostaChamado(autor, mensagem.trim()));
        if (chamado.getStatus() == com.wattron.model.StatusChamado.RESPONDIDO) chamado.iniciarAtendimento();
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado responderAdministrador(Long chamadoId, String emailAdministrador, String mensagem) {
        var chamado = chamados.findById(chamadoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Chamado não encontrado."));
        if (chamado.getStatus() == com.wattron.model.StatusChamado.ENCERRADO) {
            throw new OrcamentoIndisponivelException("Este chamado está encerrado.");
        }
        var autor = usuarios.findByEmailIgnoreCase(emailAdministrador)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Usuário não encontrado."));
        chamado.adicionarResposta(new RespostaChamado(autor, mensagem.trim()));
        chamado.marcarRespondido();
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado iniciarAtendimento(Long chamadoId) {
        var chamado = chamados.findById(chamadoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Chamado não encontrado."));
        chamado.iniciarAtendimento();
        return chamados.save(chamado);
    }

    @Transactional
    public Chamado encerrar(Long chamadoId) {
        var chamado = chamados.findById(chamadoId)
                .orElseThrow(() -> new OrcamentoIndisponivelException("Chamado não encontrado."));
        chamado.encerrar();
        return chamados.save(chamado);
    }
}
