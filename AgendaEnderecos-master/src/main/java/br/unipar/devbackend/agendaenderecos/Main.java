package br.unipar.devbackend.agendaenderecos;

import br.unipar.devbackend.agendaenderecos.dao.ClienteDAO;
import br.unipar.devbackend.agendaenderecos.dao.EnderecoDAO;
import br.unipar.devbackend.agendaenderecos.model.Cliente;
import br.unipar.devbackend.agendaenderecos.model.Endereco;
import br.unipar.devbackend.agendaenderecos.service.ViaCepService;
import br.unipar.devbackend.agendaenderecos.utils.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import jakarta.xml.bind.JAXBException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;



public class Main {

    public static void main(String[] args)throws IOException, JAXBException {
        Scanner sc = new Scanner(System.in);
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("agendaEnderecosPU");
        EntityManager em = emf.createEntityManager();
        EnderecoDAO enderecoDAO = new EnderecoDAO(em);
        ClienteDAO clienteDAO = new ClienteDAO(em);
        Endereco endereco = new Endereco();

        /*
        String cep = "85801200";
        ViaCepService viacep = new ViaCepService();
        Endereco endereco = viacep.buscarCep(cep);


        System.out.println("CEP " + endereco.getCep() +
                ", Logradouro: " + endereco.getLogradouro() +
                ", Bairro " + endereco.getBairro() +
                ", Localidade: " + endereco.getLocalidade());
*/
        try {
            System.out.println("Digite o CEP: ");
            String cep = sc.nextLine().trim();

            //Consulta no Banco
            List<Endereco> enderecos = enderecoDAO.findByCep(cep);

            //Endereco endereco;
            if (!enderecos.isEmpty()) {
                System.out.println("CEP encontrado no banco!");
                endereco = enderecos.get(0);
            } else {
                System.out.println("CEP não encontrado. Consultar API Via CEP... ");
            }

            //Consulta na API Via CEP
            String xml = consultarViaCEP(cep);
            endereco = Endereco.unmarshalFromString(xml);

            //Grava o endereço no banco
            enderecoDAO.gravar(endereco);
            System.out.println("Novo endereço cadastrado no banco!");


            //Solicita dados do cliente
            Cliente cliente = new Cliente();
            System.out.println("Digite o nome do Cliente: ");
            cliente.setNome(sc.nextLine());
            System.out.println("Digite o emial do cliente: ");
            cliente.setEmail(sc.nextLine());


            System.out.println("Digite a data de nascimento (dd/MM/yyyy):");
            String data = scanner.nextLine();
            cliente.setDataNascimento(new SimpleDateFormat("dd/MM/yyyy").parse(data));

            // Relaciona cliente com endereço
            cliente.getEnderecos().add(endereco);
            endereco.setCliente(cliente);

            // Salva o cliente no banco
            clienteDAO.gravar(cliente);

            System.out.println("Cliente cadastrado com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
            scanner.close();
        }
    }
    // Metodo para consultar a API ViaCEP
private static String consultarViaCEP(String cep) throws Exception {
    String url = "https://viacep.com.br/ws/" + cep + "/xml/";
    HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
    con.setRequestMethod("GET");

    BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
    String inputLine;
    StringBuilder response = new StringBuilder();

    while ((inputLine = in.readLine()) != null) {
        response.append(inputLine);
    }

    in.close();
    return response.toString();
    }
}




                    /*EntityManagerUtil.getEmf();

        EnderecoDAO dao = new EnderecoDAO(EntityManagerUtil.getEm());
        List<Endereco> enderecos = dao.findByCep("85801200");

        for(Endereco end : enderecos) {
            System.out.println("CEP: " + end.getCep() +
                    ", Logradouro: " + end.getLogradouro() +
                    ", Bairro: " + end.getBairro() +
                    ", Localidade: " + end.getLocalidade() +
                    "/" + end.getUf());
        }

        EntityManagerUtil.closeEmf();*/

//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf();
//
//        EntityManager em = EntityManagerUtil.getEm(); //entity manager (responsável pela requisição)
//        Cliente cliente = em.find(Cliente.class, 1); //encontra cliente id=1 find = select where id...
//
//        try {
//            em.getTransaction().begin(); //abrindo transação
//            em.remove(cliente); // remove = delete
//            em.getTransaction().commit(); // confirma que é isso mesmo
//        } catch (Exception ex) {
//            em.getTransaction().rollback();
//            System.out.println("Algo de errado não deu certo: " + ex.getMessage());
//        } finally {
//            if(em.isOpen()) {
//                em.close();
//                System.out.println("EntityManager fechado.");
//            }
//            System.out.println("Cliente removido: " + cliente.getNome());
//        }
//
//        EntityManagerUtil.closeEmf();
//    }

//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf(); //factory
//
//        EntityManager em = EntityManagerUtil.getEm(); //entity manager (responsável pela requisção)
//        Cliente cliente = em.find(Cliente.class, 1); //encontra cliente id=1 find = select
//
//        System.out.println("Email anterior do " + cliente.getNome() +": " + cliente.getEmail());
//
//        cliente.setEmail("zezejoao@unipar.br"); // edita o email
//
//        try {
//            em.getTransaction().begin(); //bloco de transacao
//            em.merge(cliente); // merge = update != persist = insert
//            em.getTransaction().commit();
//        } catch (Exception ex) {
//            em.getTransaction().rollback();
//            System.out.println("Algo de errado não deu certo: " + ex.getMessage());
//        } finally {
//            if(em.isOpen()) {
//                em.close();
//                System.out.println("EntityManager fechado.");
//            }
//            System.out.println("Email novo do " + cliente.getNome() +": " + cliente.getEmail());
//        }
//
//        EntityManagerUtil.closeEmf();
//    }

//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf();
//
//        EntityManager em = EntityManagerUtil.getEm();
//        List<Cliente> clientes = new ArrayList<>();
//        clientes = em.createQuery("SELECT t FROM Cliente t", Cliente.class).getResultList();
//
//        for(Cliente cli : clientes) {
//            System.out.println(cli.getId() + " - " + cli.getNome());
//        }
//    }
//
//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf();
//
//        EntityManager em = EntityManagerUtil.getEm();
//        Cliente cliente = em.find(Cliente.class, 1);
//
//        System.out.println("Cliente: " + cliente.getNome() +
//                ", Email: " + cliente.getEmail() +
//                ", Data de Nascimento: " + cliente.getDataNascimento());
//        System.out.println("Endereços do Cliente " + cliente.getNome());
//        for (Endereco end : cliente.getEnderecos()) {
//            System.out.println("CEP: " + end.getCep() +
//                    ", Logradouro: " + end.getLogradouro() +
//                    ", Bairro: " + end.getBairro() +
//                    ", Localidade: " + end.getLocalidade() + "/" + end.getUf());
//        }
//
//    }
//
//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf();
//
//        Cliente cliente = new Cliente();
//        cliente.setNome("João Zé");
//        cliente.setEmail("joaozeze@gmail.com");
//        cliente.setDataNascimento(new Date("1990/01/01"));
//
//        Endereco endereco = new Endereco();
//        endereco.setCep("85975-169");
//        endereco.setLogradouro("Rua das Flores");
//        endereco.setBairro("Caixa Prego");
//        endereco.setLocalidade("Cascavel");
//        endereco.setUf("PR");
//        endereco.setCliente(cliente);
//
//        cliente.getEnderecos().add(endereco);
//
//        EntityManager em = EntityManagerUtil.getEm();
//        try {
//            em.getTransaction().begin();
//            em.persist(cliente);
//            em.getTransaction().commit();
//        } catch (Exception ex) {
//            em.getTransaction().rollback();
//            System.out.println("Erro ao persistir o cliente: " + ex.getMessage());
//        } finally {
//            if (em.isOpen()) {
//                em.close();
//                System.out.println("EntityManager fechado.");
//            }
//            EntityManagerUtil.closeEmf();
//        }
//
//    }
//
//    //primeiro contato com entitymanager persistimos um endereço
//
//    public static void main(String[] args) {
//        EntityManagerUtil.getEmf();
//
//        System.out.println("Hello World");
//        Endereco endereco = new Endereco();
//        endereco.setCep("85900-199");
//        endereco.setLogradouro("Rua do Lego");
//        endereco.setComplemento("apto 101");
//        endereco.setBairro("Centro");
//        endereco.setLocalidade("Toledo");
//        endereco.setUf("PR");
//        EntityManager em = EntityManagerUtil.getEm();
//        try {
//            em.getTransaction().begin();
//            em.persist(endereco);
//            em.getTransaction().commit();
//        } catch (Exception ex) {
//            em.getTransaction().rollback();
//            System.out.println("Erro ao persistir o endereço: " + ex.getMessage());
//        } finally {
//            if (em.isOpen()) {
//                em.close();
//                System.out.println("EntityManager fechado.");
//            }
//            EntityManagerUtil.closeEmf();
//        }
//    }

