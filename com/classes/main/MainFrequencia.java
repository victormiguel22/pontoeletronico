package com.classes.main;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.classes.BO.RegistroPontoBO;
import com.classes.BO.MarcacaoPontoBO;
import com.classes.BO.AusenciaBO;

import com.classes.DTO.RegistroPonto;
import com.classes.DTO.MarcacaoPonto;
import com.classes.DTO.Ausencia;
import com.classes.DTO.Funcionario;
import com.classes.DTO.Sessao;

import com.classes.util.CalculadoraFrequencia;

public class MainFrequencia {

    private static final RegistroPontoBO registroBO =
            new RegistroPontoBO();

    private static final MarcacaoPontoBO marcacaoBO =
            new MarcacaoPontoBO();

    private static final AusenciaBO ausenciaBO =
            new AusenciaBO();

    public static void exibirMenu(
            Scanner entrada, Sessao sessao) {

        if (sessao == null) {
            System.out.println("Acesso negado!");
            return;
        }

        if (sessao.isAdministrador()) {
            menuAdministrador(entrada, sessao);
        } else {
            menuFuncionario(entrada, sessao);
        }
    }

    // ==========================================
    // MENU DO ADMINISTRADOR
    // ==========================================

    private static void menuAdministrador(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n================================");
            System.out.println("      GERENCIAR FREQUENCIA");
            System.out.println("================================");
            System.out.println("1 - Gerenciar jornadas");
            System.out.println("2 - Gerenciar marcacoes");
            System.out.println("3 - Gerenciar ausencias");
            System.out.println("4 - Consultar resumo da jornada");
            System.out.println("0 - Voltar");

            opcao = ler(entrada, "Escolha uma opcao: ");

            try {

                switch (opcao) {

                case "1":
                    menuJornadas(entrada, sessao);
                    break;

                case "2":
                    menuMarcacoes(entrada, sessao);
                    break;

                case "3":
                    menuAusencias(entrada, sessao);
                    break;

                case "4":
                    consultarResumo(entrada, sessao);
                    break;

                case "0":
                    break;

                default:
                    System.out.println("Opcao invalida!");
                }

            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }

        } while (!opcao.equals("0"));
    }

    // ==========================================
    // MENU DO FUNCIONARIO
    // ==========================================

    private static void menuFuncionario(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n================================");
            System.out.println("       MENU DO FUNCIONARIO");
            System.out.println("================================");

            System.out.println("Funcionario: "
                    + sessao.getFuncionario().getNomeFuncionario());

            System.out.println("1 - Registrar entrada");
            System.out.println("2 - Registrar saida");
            System.out.println("3 - Consultar minhas jornadas");
            System.out.println("4 - Consultar minhas marcacoes");
            System.out.println("5 - Consultar minhas ausencias");
            System.out.println("6 - Apresentar justificativa");
            System.out.println("7 - Consultar resumo da jornada");
            System.out.println("0 - Logout");

            opcao = ler(entrada, "Escolha uma opcao: ");

            try {

                switch (opcao) {

                case "1":
                    registrarPonto(entrada, sessao, "ENTRADA");
                    break;

                case "2":
                    registrarPonto(entrada, sessao, "SAIDA");
                    break;

                case "3":
                    exibirLista(
                            registroBO.pesquisarPropriosRegistros(sessao));
                    break;

                case "4":
                    pesquisarMarcacoesPorRegistro(entrada, sessao);
                    break;

                case "5":
                    exibirLista(
                            ausenciaBO.pesquisarPorFuncionario(sessao));
                    break;

                case "6":
                    apresentarJustificativa(entrada, sessao);
                    break;

                case "7":
                    consultarResumo(entrada, sessao);
                    break;

                case "0":
                    System.out.println("Logout realizado!");
                    break;

                default:
                    System.out.println("Opcao invalida!");
                }

            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }

        } while (!opcao.equals("0"));
    }

    // ==========================================
    // MENU DE JORNADAS
    // ==========================================

    private static void menuJornadas(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n--- GERENCIAR JORNADAS ---");
            System.out.println("1 - Cadastrar jornada");
            System.out.println("2 - Alterar jornada");
            System.out.println("3 - Excluir jornada");
            System.out.println("4 - Consultar por ID");
            System.out.println("5 - Consultar por funcionario");
            System.out.println("6 - Consultar por data");
            System.out.println("7 - Listar todas");
            System.out.println("8 - Encerrar jornada");
            System.out.println("0 - Voltar");

            opcao = ler(entrada, "Escolha uma opcao: ");

            try {

                switch (opcao) {

                case "1":
                    cadastrarJornada(entrada, sessao);
                    break;

                case "2":
                    alterarJornada(entrada, sessao);
                    break;

                case "3":
                    excluirJornada(entrada, sessao);
                    break;

                case "4":
                    exibirObjeto(
                            consultarJornada(entrada, sessao));
                    break;

                case "5":
                    pesquisarJornadasPorFuncionario(entrada, sessao);
                    break;

                case "6":
                    pesquisarJornadaPorData(entrada, sessao);
                    break;

                case "7":
                    exibirLista(registroBO.pesquisarTodos(sessao));
                    break;

                case "8":
                    encerrarJornada(entrada, sessao);
                    break;

                case "0":
                    break;

                default:
                    System.out.println("Opcao invalida!");
                }

            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }

        } while (!opcao.equals("0"));
    }

    private static void cadastrarJornada(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro = new RegistroPonto();

        registro.setIdRegistroPonto(
                ler(entrada, "ID da jornada: "));

        preencherJornada(entrada, registro);

        exibirResultado(
                registroBO.inserir(registro, sessao));
    }

    private static void alterarJornada(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro =
                consultarJornada(entrada, sessao);

        if (registro == null) {
            System.out.println("Jornada nao encontrada!");
            return;
        }

        System.out.println(registro);

        preencherJornada(entrada, registro);

        exibirResultado(
                registroBO.alterar(registro, sessao));
    }

    private static void excluirJornada(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro =
                consultarJornada(entrada, sessao);

        if (registro == null) {
            System.out.println("Jornada nao encontrada!");
            return;
        }

        System.out.println(registro);

        System.out.println("ATENCAO: as marcacoes e ausencias "
                + "vinculadas tambem serao excluidas.");

        if (confirmar(entrada, "Confirma a exclusao?")) {

            exibirResultado(
                    registroBO.excluir(registro, sessao));
        }
    }

    private static RegistroPonto consultarJornada(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro = new RegistroPonto(
                ler(entrada, "ID da jornada: "));

        return registroBO.procurarPorCodigo(registro, sessao);
    }

    private static void pesquisarJornadasPorFuncionario(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro = new RegistroPonto();

        registro.setIdFuncionario(
                ler(entrada, "ID do funcionario: "));

        exibirLista(
                registroBO.pesquisarPorFuncionario(registro, sessao));
    }

    private static void pesquisarJornadaPorData(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro = new RegistroPonto();

        registro.setIdFuncionario(
                ler(entrada, "ID do funcionario: "));

        registro.setDataTrabalho(
                lerData(entrada, "Data de trabalho (AAAA-MM-DD): "));

        exibirObjeto(
                registroBO.procurarPorData(registro, sessao));
    }

    private static void encerrarJornada(
            Scanner entrada, Sessao sessao) {

        RegistroPonto registro =
                consultarJornada(entrada, sessao);

        if (registro == null) {
            System.out.println("Jornada nao encontrada!");
            return;
        }

        if (registroBO.encerrarJornada(registro, sessao)) {

            System.out.println("Jornada encerrada com sucesso!");

            RegistroPonto atualizado =
                    registroBO.procurarPorCodigo(registro, sessao);

            exibirObjeto(atualizado);

        } else {

            System.out.println("Nao foi possivel encerrar a jornada.");
            System.out.println("Verifique as marcacoes ou a ausencia.");
        }
    }

    private static void preencherJornada(
            Scanner entrada, RegistroPonto registro) {

        registro.setIdFuncionario(
                ler(entrada, "ID do funcionario: "));

        registro.setDataTrabalho(
                lerData(entrada, "Data de trabalho (AAAA-MM-DD): "));

        registro.setEhFeriado(
                lerBooleano(entrada, "Eh feriado?"));

        registro.setHorarioEntradaPrevisto(
                lerHorario(entrada, "Entrada prevista (HH:MM): "));

        registro.setHorarioSaidaPrevisto(
                lerHorario(entrada, "Saida prevista (HH:MM): "));
    }

    // ==========================================
    // MENU DE MARCACOES
    // ==========================================

    private static void menuMarcacoes(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n--- GERENCIAR MARCACOES ---");
            System.out.println("1 - Cadastrar marcacao manual");
            System.out.println("2 - Alterar marcacao");
            System.out.println("3 - Excluir marcacao");
            System.out.println("4 - Consultar por ID");
            System.out.println("5 - Consultar por jornada");
            System.out.println("6 - Listar todas");
            System.out.println("0 - Voltar");

            opcao = ler(entrada, "Escolha uma opcao: ");

            try {

                switch (opcao) {

                case "1":
                    cadastrarMarcacao(entrada, sessao);
                    break;

                case "2":
                    alterarMarcacao(entrada, sessao);
                    break;

                case "3":
                    excluirMarcacao(entrada, sessao);
                    break;

                case "4":
                    exibirObjeto(
                            consultarMarcacao(entrada, sessao));
                    break;

                case "5":
                    pesquisarMarcacoesPorRegistro(entrada, sessao);
                    break;

                case "6":
                    exibirLista(marcacaoBO.pesquisarTodos(sessao));
                    break;

                case "0":
                    break;

                default:
                    System.out.println("Opcao invalida!");
                }

            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }

        } while (!opcao.equals("0"));
    }

    private static void cadastrarMarcacao(
            Scanner entrada, Sessao sessao) {

        MarcacaoPonto marcacao = new MarcacaoPonto();

        marcacao.setIdRegistroPonto(
                ler(entrada, "ID da jornada: "));

        preencherMarcacao(entrada, marcacao);

        exibirResultado(
                marcacaoBO.inserir(marcacao, sessao));
    }

    private static void alterarMarcacao(
            Scanner entrada, Sessao sessao) {

        MarcacaoPonto marcacao =
                consultarMarcacao(entrada, sessao);

        if (marcacao == null) {
            System.out.println("Marcacao nao encontrada!");
            return;
        }

        System.out.println(marcacao);

        preencherMarcacao(entrada, marcacao);

        exibirResultado(
                marcacaoBO.alterar(marcacao, sessao));
    }

    private static void excluirMarcacao(
            Scanner entrada, Sessao sessao) {

        MarcacaoPonto marcacao =
                consultarMarcacao(entrada, sessao);

        if (marcacao == null) {
            System.out.println("Marcacao nao encontrada!");
            return;
        }

        System.out.println(marcacao);

        if (confirmar(entrada, "Confirma a exclusao?")) {

            exibirResultado(
                    marcacaoBO.excluir(marcacao, sessao));
        }
    }

    private static MarcacaoPonto consultarMarcacao(
            Scanner entrada, Sessao sessao) {

        MarcacaoPonto marcacao = new MarcacaoPonto(
                lerInteiro(entrada, "ID da marcacao: "));

        return marcacaoBO.procurarPorCodigo(marcacao, sessao);
    }

    private static void pesquisarMarcacoesPorRegistro(
            Scanner entrada, Sessao sessao) {

        String idFuncionario;

        if (sessao.isAdministrador()) {

            idFuncionario = ler(entrada, "ID do funcionario: ");

        } else {

            idFuncionario = sessao.getIdFuncionario();
        }

        RegistroPonto consulta = new RegistroPonto();

        consulta.setIdFuncionario(idFuncionario);

        List<RegistroPonto> registros =
                registroBO.pesquisarPorFuncionario(consulta, sessao);

        if (registros == null) {

            System.out.println("Erro ao consultar jornadas.");
            return;
        }

        if (registros.isEmpty()) {

            System.out.println("Nenhuma jornada encontrada.");
            return;
        }

        DateTimeFormatter formatoData =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        DateTimeFormatter formatoDataHora =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        RegistroPonto jornada;

        if (registros.size() == 1) {

            jornada = registros.get(0);

        } else {

            System.out.println("\n--- JORNADAS DISPONIVEIS ---");

            for (int i = 0; i < registros.size(); i++) {

                RegistroPonto registro = registros.get(i);

                System.out.println((i + 1) + " - "
                        + registro.getDataTrabalho()
                                .toLocalDate().format(formatoData)
                        + " | " + registro.getSituacaoPonto());
            }

            System.out.println("0 - Voltar");

            int opcao = lerInteiro(
                    entrada, "\nQual jornada deseja consultar? ");

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > registros.size()) {

                System.out.println("Opcao invalida!");
                return;
            }

            jornada = registros.get(opcao - 1);
        }

        MarcacaoPonto marcacao = new MarcacaoPonto();

        marcacao.setIdRegistroPonto(
                jornada.getIdRegistroPonto());

        List<MarcacaoPonto> marcacoes =
                marcacaoBO.pesquisarPorRegistro(marcacao, sessao);

        System.out.println("\n--- MARCACOES DA JORNADA ---");

        System.out.println("Data: "
                + jornada.getDataTrabalho()
                        .toLocalDate().format(formatoData));

        if (marcacoes == null) {

            System.out.println("Erro ao consultar marcacoes.");
            return;
        }

        if (marcacoes.isEmpty()) {

            System.out.println("Nenhuma marcacao registrada.");
            return;
        }

        for (MarcacaoPonto m : marcacoes) {

            System.out.println(m.getTipoMarcacao()
                    + " - "
                    + m.getDataHora().toLocalDateTime()
                            .format(formatoDataHora));
        }

        System.out.println("\nTotal de marcacoes: "
                + marcacoes.size());
    }

    private static void preencherMarcacao(
            Scanner entrada, MarcacaoPonto marcacao) {

        marcacao.setDataHora(Timestamp.valueOf(
                ler(entrada,
                        "Data e hora (AAAA-MM-DD HH:MM:SS): ")));

        marcacao.setTipoMarcacao(
                ler(entrada, "Tipo (ENTRADA/SAIDA): ")
                        .toUpperCase(java.util.Locale.ROOT));
    }

    private static void registrarPonto(
            Scanner entrada, Sessao sessao, String tipo) {

        List<RegistroPonto> registros =
                registroBO.pesquisarPropriosRegistros(sessao);

        if (registros == null) {
            System.out.println("Erro ao consultar jornadas.");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDate hoje = agora.toLocalDate();

        RegistroPonto jornadaHoje = null;
        RegistroPonto jornadaNoturna = null;
        RegistroPonto jornadaComEntrada = null;

        for (RegistroPonto registro : registros) {

            if (!"Em andamento".equals(
                    registro.getSituacaoPonto())) {
                continue;
            }

            LocalDate data =
                    registro.getDataTrabalho().toLocalDate();

            boolean noturna =
                    registro.getHorarioSaidaPrevisto().before(
                            registro.getHorarioEntradaPrevisto());

            boolean jornadaDeHoje = data.equals(hoje);

            boolean noturnaAnterior =
                    noturna && data.plusDays(1).equals(hoje);

            if (!jornadaDeHoje && !noturnaAnterior) {
                continue;
            }

            MarcacaoPonto consulta = new MarcacaoPonto();

            consulta.setIdRegistroPonto(
                    registro.getIdRegistroPonto());

            List<MarcacaoPonto> marcacoes =
                    marcacaoBO.pesquisarPorRegistro(consulta, sessao);

            if (marcacoes == null) {
                System.out.println("Erro ao consultar marcacoes.");
                return;
            }

            if (!marcacaoBO.validarSequencia(marcacoes, false)) {
                System.out.println("Sequencia de marcacoes invalida.");
                return;
            }

            if (marcacoes.size() % 2 != 0) {

                if (jornadaComEntrada != null) {
                    System.out.println("Existem jornadas conflitantes.");
                    System.out.println("Procure o administrador.");
                    return;
                }

                jornadaComEntrada = registro;
            }

            if (jornadaDeHoje) {

                jornadaHoje = registro;

            } else if (agora.toLocalTime().isBefore(
                    registro.getHorarioSaidaPrevisto().toLocalTime())) {

                jornadaNoturna = registro;
            }
        }

        RegistroPonto jornada;

        if ("SAIDA".equals(tipo)) {

            jornada = jornadaComEntrada;

            if (jornada == null) {
                System.out.println("Nenhuma entrada registrada em aberto.");
                return;
            }

        } else {

            if (jornadaComEntrada != null) {

                System.out.println("Voce ja possui uma entrada em aberto.");
                System.out.println("Registre a saida primeiro.");
                return;
            }

            if (jornadaNoturna != null) {
                jornada = jornadaNoturna;
            } else {
                jornada = jornadaHoje;
            }

            if (jornada == null) {
                System.out.println("Nenhuma jornada disponivel.");
                return;
            }
        }

        if (marcacaoBO.registrarProprioPonto(
                jornada.getIdRegistroPonto(), tipo, sessao)) {

            System.out.println(tipo + " registrada com sucesso!");

            System.out.println("Data e hora: "
                    + Timestamp.valueOf(
                            LocalDateTime.now().withNano(0)));

        } else {

            System.out.println("Nao foi possivel registrar o ponto.");
        }
    }
    
    // ==========================================
    // MENU DE AUSENCIAS
    // ==========================================

    private static void menuAusencias(
            Scanner entrada, Sessao sessao) {

        String opcao;

        do {

            System.out.println("\n--- GERENCIAR AUSENCIAS ---");
            System.out.println("1 - Cadastrar ausencia");
            System.out.println("2 - Alterar ausencia");
            System.out.println("3 - Excluir ausencia");
            System.out.println("4 - Consultar por ID");
            System.out.println("5 - Consultar por funcionario");
            System.out.println("6 - Consultar por jornada");
            System.out.println("7 - Listar todas");
            System.out.println("8 - Analisar justificativa");
            System.out.println("9 - Listar justificativas pendentes");
            System.out.println("0 - Voltar");

            opcao = ler(entrada, "Escolha uma opcao: ");

            try {

                switch (opcao) {

                case "1":
                    cadastrarAusencia(entrada, sessao);
                    break;

                case "2":
                    alterarAusencia(entrada, sessao);
                    break;

                case "3":
                    excluirAusencia(entrada, sessao);
                    break;

                case "4":
                    exibirObjeto(
                            consultarAusencia(entrada, sessao));
                    break;

                case "5":
                    pesquisarAusenciasPorFuncionario(entrada, sessao);
                    break;

                case "6":
                    pesquisarAusenciaPorRegistro(entrada, sessao);
                    break;

                case "7":
                    exibirLista(ausenciaBO.pesquisarTodos(sessao));
                    break;

                case "8":
                    analisarJustificativa(entrada, sessao);
                    break;

                case "9":
                    listarJustificativasPendentes(sessao);
                    break;

                case "0":
                    break;

                default:
                    System.out.println("Opcao invalida!");
                }

            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }

        } while (!opcao.equals("0"));
    }

    private static void cadastrarAusencia(
            Scanner entrada, Sessao sessao) {

        Ausencia ausencia = new Ausencia();

        ausencia.setIdRegistroPonto(
                ler(entrada, "ID da jornada: "));

        preencherAusencia(entrada, ausencia);

        exibirResultado(
                ausenciaBO.inserir(ausencia, sessao));
    }

    private static void alterarAusencia(
            Scanner entrada, Sessao sessao) {

        Ausencia ausencia =
                consultarAusencia(entrada, sessao);

        if (ausencia == null) {
            System.out.println("Ausencia nao encontrada!");
            return;
        }

        System.out.println(ausencia);

        preencherAusencia(entrada, ausencia);

        exibirResultado(
                ausenciaBO.alterar(ausencia, sessao));
    }

    private static void excluirAusencia(
            Scanner entrada, Sessao sessao) {

        Ausencia ausencia =
                consultarAusencia(entrada, sessao);

        if (ausencia == null) {
            System.out.println("Ausencia nao encontrada!");
            return;
        }

        System.out.println(ausencia);

        if (confirmar(entrada, "Confirma a exclusao?")) {

            exibirResultado(
                    ausenciaBO.excluir(ausencia, sessao));
        }
    }

    private static Ausencia consultarAusencia(
            Scanner entrada, Sessao sessao) {

        Ausencia ausencia = new Ausencia(
                lerInteiro(entrada, "ID da ausencia: "));

        return ausenciaBO.procurarPorCodigo(ausencia, sessao);
    }

    private static void pesquisarAusenciasPorFuncionario(
            Scanner entrada, Sessao sessao) {

        Funcionario funcionario = new Funcionario(
                ler(entrada, "ID do funcionario: "));

        exibirLista(
                ausenciaBO.pesquisarPorFuncionario(funcionario, sessao));
    }

    private static void pesquisarAusenciaPorRegistro(
            Scanner entrada, Sessao sessao) {

        Ausencia ausencia = new Ausencia();

        ausencia.setIdRegistroPonto(
                ler(entrada, "ID da jornada: "));

        exibirObjeto(
                ausenciaBO.procurarPorRegistro(ausencia, sessao));
    }

    private static void preencherAusencia(
            Scanner entrada, Ausencia ausencia) {

        ausencia.setTipoAusencia(
                ler(entrada, "Tipo de ausencia: "));

        ausencia.setFaltaSemAviso(
                lerBooleano(entrada, "Falta sem aviso?"));
    }

    private static void apresentarJustificativa(
            Scanner entrada, Sessao sessao) {

        System.out.println("\n--- MINHAS AUSENCIAS ---");

        exibirLista(
                ausenciaBO.pesquisarPorFuncionario(sessao));

        Ausencia ausencia =
                consultarAusencia(entrada, sessao);

        if (ausencia == null) {
            System.out.println("Ausencia nao encontrada!");
            return;
        }

        ausencia.setJustificativa(
                ler(entrada, "Informe a justificativa: "));

        if (ausenciaBO.apresentarJustificativa(ausencia, sessao)) {

            System.out.println("Justificativa enviada com sucesso!");
            System.out.println("Aguarde a analise do administrador.");

        } else {

            System.out.println("Nao foi possivel enviar a justificativa.");
        }
    }

    private static void analisarJustificativa(
            Scanner entrada, Sessao sessao) {

        listarJustificativasPendentes(sessao);

        Ausencia ausencia =
                consultarAusencia(entrada, sessao);

        if (ausencia == null) {
            System.out.println("Ausencia nao encontrada!");
            return;
        }

        if (!"PENDENTE".equals(
                ausencia.getSituacaoJustificativa())) {

            System.out.println("Nao existe justificativa pendente.");
            return;
        }

        System.out.println(ausencia);
        System.out.println("Justificativa: "
                + ausencia.getJustificativa());

        System.out.println("1 - Aprovar");
        System.out.println("2 - Rejeitar");
        System.out.println("0 - Cancelar");

        String opcao = ler(entrada, "Escolha uma opcao: ");

        if (opcao.equals("1")) {

            exibirResultado(
                    ausenciaBO.analisarJustificativa(
                            ausencia, true, sessao));

        } else if (opcao.equals("2")) {

            exibirResultado(
                    ausenciaBO.analisarJustificativa(
                            ausencia, false, sessao));

        } else if (!opcao.equals("0")) {

            System.out.println("Opcao invalida!");
        }
    }

    private static void listarJustificativasPendentes(
            Sessao sessao) {

        List<Ausencia> ausencias =
                ausenciaBO.pesquisarTodos(sessao);

        if (ausencias == null) {
            System.out.println("Erro ao consultar ausencias.");
            return;
        }

        int quantidade = 0;

        System.out.println("\n--- JUSTIFICATIVAS PENDENTES ---");

        for (Ausencia ausencia : ausencias) {

            if ("PENDENTE".equals(
                    ausencia.getSituacaoJustificativa())) {

                System.out.println(ausencia);
                quantidade++;
            }
        }

        System.out.println("Total de pendencias: " + quantidade);
    }

    // ==========================================
    // RESUMO DE FREQUENCIA
    // ==========================================

    private static void consultarResumo(
            Scanner entrada, Sessao sessao) {

        String idFuncionario;

        if (sessao.isAdministrador()) {

            idFuncionario = ler(entrada, "ID do funcionario: ");

        } else {

            idFuncionario = sessao.getIdFuncionario();
        }

        RegistroPonto registro =
                localizarJornadaAtiva(idFuncionario, sessao);

        if (registro == null) {

            System.out.println("Nenhuma jornada ativa disponivel.");
            return;
        }

        MarcacaoPonto marcacao = new MarcacaoPonto();

        marcacao.setIdRegistroPonto(
                registro.getIdRegistroPonto());

        List<MarcacaoPonto> marcacoes =
                marcacaoBO.pesquisarPorRegistro(marcacao, sessao);

        if (marcacoes == null) {
            System.out.println("Erro ao consultar marcacoes.");
            return;
        }

        Ausencia consulta = new Ausencia();

        consulta.setIdRegistroPonto(
                registro.getIdRegistroPonto());

        Ausencia ausencia =
                ausenciaBO.procurarPorRegistro(consulta, sessao);

        System.out.println("\n================================");
        System.out.println("        RESUMO DA JORNADA");
        System.out.println("================================");

        System.out.println("ID: " + registro.getIdRegistroPonto());
        System.out.println("Funcionario: " + registro.getIdFuncionario());
        System.out.println("Data: " + registro.getDataTrabalho());
        System.out.println("Situacao: " + registro.getSituacaoPonto());

        System.out.println("Entrada prevista: "
                + registro.getHorarioEntradaPrevisto());

        System.out.println("Saida prevista: "
                + registro.getHorarioSaidaPrevisto());

        try {

            long previstos =
                    CalculadoraFrequencia.calcularMinutosPrevistos(
                            registro);

            System.out.println("Duracao prevista: "
                    + formatarMinutos(previstos));

            if (marcacoes.isEmpty()) {

                System.out.println("Horas trabalhadas: 0h 00min");
                System.out.println("Atraso: Nao aplicavel");
                System.out.println("Saida antecipada: Nao aplicavel");
                System.out.println("Intervalo: Nao aplicavel");

            } else {

                long trabalhados =
                        CalculadoraFrequencia.calcularMinutosTrabalhados(
                                marcacoes);

                long atraso =
                        CalculadoraFrequencia.calcularMinutosAtraso(
                                registro, marcacoes);

                long intervalo =
                        CalculadoraFrequencia.calcularMinutosIntervalo(
                                marcacoes);

                System.out.println("Horas trabalhadas: "
                        + formatarMinutos(trabalhados));

                System.out.println("Atraso: "
                        + formatarMinutos(atraso));

                System.out.println("Intervalo: "
                        + formatarMinutos(intervalo));

                if ("Em andamento".equals(registro.getSituacaoPonto())
                        || marcacoes.size() % 2 != 0) {

                    System.out.println("Saida antecipada: "
                            + "Nao consolidada");

                    System.out.println("Resultados provisorios.");

                } else {

                    long antecipada =
                            CalculadoraFrequencia
                                    .calcularMinutosSaidaAntecipada(
                                            registro, marcacoes);

                    System.out.println("Saida antecipada: "
                            + formatarMinutos(antecipada));
                }
            }

        } catch (IllegalArgumentException e) {

            System.out.println("Nao foi possivel calcular a frequencia.");
            System.out.println("Motivo: " + e.getMessage());
        }

        System.out.println("\n--- MARCACOES ---");

        exibirLista(marcacoes);

        if (ausencia != null) {

            System.out.println("\n--- AUSENCIA ---");
            System.out.println(ausencia);
        }
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================
    
    private static RegistroPonto localizarJornadaAtiva(
            String idFuncionario, Sessao sessao) {

        RegistroPonto consultaRegistro = new RegistroPonto();

        consultaRegistro.setIdFuncionario(idFuncionario);

        List<RegistroPonto> registros =
                registroBO.pesquisarPorFuncionario(
                        consultaRegistro, sessao);

        if (registros == null) {
            return null;
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDate hoje = agora.toLocalDate();

        RegistroPonto jornadaHoje = null;
        RegistroPonto jornadaNoturna = null;
        RegistroPonto jornadaComEntrada = null;

        for (RegistroPonto registro : registros) {

            if (!"Em andamento".equals(
                    registro.getSituacaoPonto())) {
                continue;
            }

            LocalDate data =
                    registro.getDataTrabalho().toLocalDate();

            boolean noturna =
                    registro.getHorarioSaidaPrevisto().before(
                            registro.getHorarioEntradaPrevisto());

            boolean jornadaDeHoje = data.equals(hoje);

            boolean noturnaAnterior =
                    noturna && data.plusDays(1).equals(hoje);

            if (!jornadaDeHoje && !noturnaAnterior) {
                continue;
            }

            MarcacaoPonto consulta = new MarcacaoPonto();

            consulta.setIdRegistroPonto(
                    registro.getIdRegistroPonto());

            List<MarcacaoPonto> marcacoes =
                    marcacaoBO.pesquisarPorRegistro(consulta, sessao);

            if (!marcacaoBO.validarSequencia(marcacoes, false)) {
                return null;
            }

            if (marcacoes.size() % 2 != 0) {

                if (jornadaComEntrada != null) {
                    System.out.println("Existem jornadas conflitantes.");
                    return null;
                }

                jornadaComEntrada = registro;
            }

            if (jornadaDeHoje) {
                jornadaHoje = registro;
            } else {
                jornadaNoturna = registro;
            }
        }

        if (jornadaComEntrada != null) {
            return jornadaComEntrada;
        }

        if (jornadaNoturna != null
                && agora.toLocalTime().isBefore(
                        jornadaNoturna.getHorarioSaidaPrevisto()
                                .toLocalTime())) {

            return jornadaNoturna;
        }

        if (jornadaHoje != null) {
            return jornadaHoje;
        }

        return jornadaNoturna;
    }
    private static String ler(
            Scanner entrada, String mensagem) {

        System.out.print(mensagem);

        return entrada.nextLine().trim();
    }

    private static int lerInteiro(
            Scanner entrada, String mensagem) {

        return Integer.parseInt(
                ler(entrada, mensagem));
    }

    private static Date lerData(
            Scanner entrada, String mensagem) {

        return Date.valueOf(
                LocalDate.parse(ler(entrada, mensagem)));
    }

    private static Time lerHorario(
            Scanner entrada, String mensagem) {

        return Time.valueOf(
                LocalTime.parse(ler(entrada, mensagem)));
    }

    private static boolean lerBooleano(
            Scanner entrada, String mensagem) {

        while (true) {

            String resposta =
                    ler(entrada, mensagem + " (S/N): ");

            if (resposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (resposta.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Informe S ou N.");
        }
    }

    private static boolean confirmar(
            Scanner entrada, String mensagem) {

        boolean confirmou = lerBooleano(entrada, mensagem);

        if (!confirmou) {
            System.out.println("Operacao cancelada.");
        }

        return confirmou;
    }

    private static void exibirResultado(boolean sucesso) {

        if (sucesso) {

            System.out.println("Operacao realizada com sucesso!");

        } else {

            System.out.println("Nao foi possivel concluir a operacao.");
            System.out.println("Verifique os dados e consulte o registro.");
        }
    }

    private static void exibirObjeto(Object objeto) {

        if (objeto == null) {

            System.out.println("Registro nao encontrado ou acesso negado.");

        } else {

            System.out.println(objeto);
        }
    }

    private static void exibirLista(List<?> lista) {

        if (lista == null) {

            System.out.println("Erro na consulta ou acesso negado.");
            return;
        }

        if (lista.isEmpty()) {

            System.out.println("Nenhum registro encontrado.");
            return;
        }

        for (Object objeto : lista) {

            System.out.println(objeto);
        }

        System.out.println("\nTotal de registros: " + lista.size());
    }

    private static String formatarMinutos(long minutos) {

        long horas = minutos / 60;
        long restante = minutos % 60;

        return String.format("%dh %02dmin", horas, restante);
    }
}