package com.dgrill.controller;

import com.dgrill.dto.PedidoForm;
import com.dgrill.entity.Pedido;
import com.dgrill.entity.Produto;
import com.dgrill.exception.RegraDeNegocioException;
import com.dgrill.service.PedidoService;
import com.dgrill.service.ProdutoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ProdutoService produtoService;

    public PedidoController(PedidoService pedidoService, ProdutoService produtoService) {
        this.pedidoService = pedidoService;
        this.produtoService = produtoService;
    }

    @ModelAttribute("produtos")
    public List<Produto> produtosDisponiveis() {
        return produtoService.listarOrdenadosPorNome();
    }

    @GetMapping
    public String exibirFormulario(Model model) {
        model.addAttribute("pedidoForm", new PedidoForm());
        return "pedidos";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("pedidoForm") PedidoForm form,
                            BindingResult resultado,
                            Model model,
                            RedirectAttributes mensagens) {
        if (!resultado.hasErrors()) {
            try {
                Pedido pedido = pedidoService.registrar(form);
                mensagens.addFlashAttribute("sucesso", "Pedido registrado: %dx %s. Estoque atualizado."
                        .formatted(pedido.getQuantidade(), pedido.getProduto().getNome()));
                return "redirect:/pedidos";
            } catch (RegraDeNegocioException erro) {
                model.addAttribute("erro", erro.getMessage());
            }
        }
        return "pedidos";
    }
}
