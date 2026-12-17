package com.companybot.service;

import com.companybot.dto.UsuarioPerfil;
import com.companybot.entity.Person;
import com.companybot.entity.Usuario;
import com.companybot.repository.PersonRepository;
import com.companybot.repository.UsuarioRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UsuarioRepository usuarioRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final Object registroLock = new Object();

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PersonRepository personRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean validarEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public boolean validarSenha(String senha) {
        if (senha == null) {
            return false;
        }
        String valor = senha.trim();
        return valor.length() >= 6 && valor.length() <= 20
                && valor.chars().noneMatch(Character::isWhitespace);
    }

    private String normalizarLogin(String deslogin) {
        return deslogin == null ? null : deslogin.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String nomeCompleto(String nome, String sobrenome) {
        String completo = (nome == null ? "" : nome.trim())
                + " "
                + (sobrenome == null ? "" : sobrenome.trim());
        return completo.trim().replaceAll("\\s+", " ");
    }

    /**
     * Método legado, mantido apenas para compatibilidade de testes.
     * A autenticação real é feita por {@link UsuarioDetailsService} via Spring Security.
     */
    @Deprecated(forRemoval = true)
    @Transactional(readOnly = true)
    public Optional<Usuario> autenticar(String deslogin, String despassword) {
        Optional<Usuario> usuario = usuarioRepository.findLatestByDeslogin(deslogin);
        if (usuario.isEmpty() || !passwordEncoder.matches(despassword, usuario.get().getDespassword())) {
            return Optional.empty();
        }
        return usuario;
    }

    /** Equivalente a User::getFromSession (usuario logado + dados da tb_persons). */
    @Transactional(readOnly = true)
    public Optional<UsuarioPerfil> perfilAtual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        return byDeslogin(auth.getName());
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioPerfil> byDeslogin(String deslogin) {
        Optional<Usuario> usuario = usuarioRepository.findLatestByDeslogin(deslogin);
        if (usuario.isEmpty()) {
            return Optional.empty();
        }
        Optional<Person> person = personRepository.findById(usuario.get().getIdperson());
        return Optional.of(UsuarioPerfil.of(usuario.get(), person.orElse(null)));
    }

    /** Registro novo (POST /registrar). */
    @Transactional
    public Usuario registrar(String nome, String sobrenome, String deslogin, String despassword)
        throws IllegalArgumentException {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Por favor, informe o nome!");
        }
        String login = normalizarLogin(deslogin);
        if (!validarEmail(login)) {
            throw new IllegalArgumentException("Por favor, informe um e-mail em formato válido!");
        }
        if (!validarSenha(despassword)) {
            throw new IllegalArgumentException("A senha deve ter, no mínimo, 6 caracteres e, no máximo, 20!");
        }
        // Serializa o cadastro nesta instância; o índice único em tb_users.deslogin
        // continua sendo necessário para proteger contra múltiplas instâncias.
        synchronized (registroLock) {
            if (usuarioRepository.existsByDesloginIgnoreCase(login)) {
                throw new IllegalArgumentException("Este e-mail já está cadastrado!");
            }

            String nomeCompletoFormatado = nomeCompleto(nome, sobrenome);

            Person person = new Person();
            person.setDesperson(nomeCompletoFormatado);
            person.setDesemail(login);
            person.setDesnick(nomeCompletoFormatado);
            person.setDtregister(LocalDateTime.now());
            person = personRepository.save(person);

            Usuario usuario = new Usuario();
            usuario.setIdperson(person.getIdperson());
            usuario.setDeslogin(login);
            usuario.setDespassword(passwordEncoder.encode(despassword));
            usuario.setInadmin(0);
            usuario.setDtregister(LocalDateTime.now());
            return usuarioRepository.save(usuario);
        }
    }

    /** Troca a senha de um usuário existente (fluxo de redefinição). */
    @Transactional
    public void alterarSenha(String deslogin, String novaSenha) {
        if (!validarSenha(novaSenha)) {
            throw new IllegalArgumentException("A senha deve ter, no mínimo, 6 caracteres e, no máximo, 20!");
        }
        Optional<Usuario> usuarioOpt = usuarioRepository.findLatestByDeslogin(deslogin);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuário não encontrado!");
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setDespassword(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    /** Busca a tb_persons vinculada ao login (usado no fluxo "esqueci minha senha"). */
    @Transactional(readOnly = true)
    public Optional<Person> pessoaPorDeslogin(String email) {
        Optional<Usuario> usuario = usuarioRepository.findLatestByDeslogin(email);
        if (usuario.isEmpty()) {
            return Optional.empty();
        }
        return personRepository.findById(usuario.get().getIdperson());
    }

    /** Atualiza dados do perfil do usuário logado (campos vazios preservam o valor atual). */
    @Transactional
    public void atualizarPerfil(String deslogin, String desperson, String nrddd, String nrphone,
                                LocalDate dtbirth) throws IllegalArgumentException {

        Optional<Usuario> usuarioOpt = usuarioRepository.findLatestByDeslogin(deslogin);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuário não encontrado!");
        }
        Optional<Person> personOpt = personRepository.findById(usuarioOpt.get().getIdperson());
        if (personOpt.isEmpty()) {
            throw new IllegalArgumentException("Perfil não encontrado!");
        }
        Person person = personOpt.get();

        if (desperson != null && !desperson.isBlank()) {
            person.setDesperson(desperson.trim());
        }
        if (nrddd != null && !nrddd.isBlank()) {
            if (!nrddd.matches("\\d{2}")) {
                throw new IllegalArgumentException("DDD deve ter exatamente 2 dígitos!");
            }
            int ddd = Integer.parseInt(nrddd);
            if (ddd < 1 || ddd > 99) {
                throw new IllegalArgumentException("DDD deve ser um número entre 1 e 99!");
            }
            person.setNrddd(ddd);
        }
        if (nrphone != null && !nrphone.isBlank()) {
            if (!nrphone.matches("\\d{8,9}")) {
                throw new IllegalArgumentException("Telefone deve ter 8 ou 9 dígitos!");
            }
            person.setNrphone(Long.parseLong(nrphone));
        }
        if (dtbirth != null && dtbirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode ser no futuro!");
        }
        if (dtbirth != null) {
            person.setDtbirth(dtbirth);
        }
        personRepository.save(person);
    }
}