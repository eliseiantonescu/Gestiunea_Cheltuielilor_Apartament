package com.project.gestiune_cheltuieli.controller;

import com.project.gestiune_cheltuieli.model.Cheltuieli;
import com.project.gestiune_cheltuieli.model.Grup;
import com.project.gestiune_cheltuieli.model.Utilizator;
import com.project.gestiune_cheltuieli.repository.CheltuieliRepository;
import com.project.gestiune_cheltuieli.repository.GrupRepository;
import com.project.gestiune_cheltuieli.repository.UtilizatorRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
public class LoginController {

    @Autowired
    private UtilizatorRepository utilizatorRepository;

    @Autowired
    private CheltuieliRepository cheltuieliRepository;

    @Autowired
    private GrupRepository grupRepository;

    @GetMapping("/")
    public String index() { return "login"; }

    // --- LOGIN ---
    @PostMapping("/login")
    public String login(@RequestParam("email") String email,
                        @RequestParam("password") String password,
                        Model model,
                        HttpSession session) {

        if (email.equals("admin@email.com") && password.equals("elisei")) {
            session.setAttribute("isAdmin", true);
            session.setAttribute("loggedInUser", "Administrator");
            return "redirect:/admin";
        }

        if (email == null || email.isEmpty() || !email.contains("@") || !email.endsWith(".com")) {
            model.addAttribute("emailError", "Format email invalid");
            return "login";
        }

        Optional<Utilizator> utilizatorOptional = utilizatorRepository.findByEmail(email);

        if (utilizatorOptional.isPresent()) {
            Utilizator utilizator = utilizatorOptional.get();
            if (password.equals("1234")) {
                session.setAttribute("loggedInUser", utilizator);
                session.setAttribute("isAdmin", false);
                return "redirect:/details";
            } else {
                model.addAttribute("loginError", "Parola este greșită.");
                return "login";
            }
        } else {
            model.addAttribute("loginError", "Utilizator negăsit.");
            return "login";
        }
    }

    // --- DETAILS (USER DASHBOARD - ACTUALIZAT CU FILTRU) ---
    @GetMapping("/details")
    public String showDetails(HttpSession session,
                              Model model,
                              @RequestParam(value = "dataCautata", required = false) LocalDate dataCautata) {

        Object userObj = session.getAttribute("loggedInUser");
        if (userObj == null || userObj instanceof String) return "redirect:/";

        Utilizator user = (Utilizator) userObj;
        model.addAttribute("user", user);

        // --- FILTRARE LISTA CHELTUIELI ---
        List<Cheltuieli> listaCheltuieli;
        if (dataCautata != null) {
            // Daca userul a ales o data, filtram
            listaCheltuieli = cheltuieliRepository.findByIdPlatitorAndDate(user.getIdUtilizator(), dataCautata);
            model.addAttribute("dataSelectata", dataCautata); // Trimitem data inapoi in pagina
        } else {
            // Daca nu, afisam tot istoricul
            listaCheltuieli = cheltuieliRepository.findByIdPlatitor(user.getIdUtilizator());
        }

        model.addAttribute("listaCheltuieli", listaCheltuieli);
        // --------------------------------

        // Grup
        Optional<Grup> grupOpt = grupRepository.gasesteGrupDupaId(user.getIdGrup());
        model.addAttribute("grup", grupOpt.orElse(new Grup()));

        // TOTALURI
        Double totalCheltuit = cheltuieliRepository.getTotalCheltuitDeMine(user.getIdUtilizator());
        Double totalDatorie = cheltuieliRepository.getTotalDatoriiMele(user.getIdUtilizator());
        Double totalDeRecuperat = cheltuieliRepository.getTotalDeRecuperat(user.getIdUtilizator());

        model.addAttribute("totalCheltuit", totalCheltuit);
        model.addAttribute("totalDatorie", totalDatorie);
        model.addAttribute("totalDeRecuperat", totalDeRecuperat);

        // LISTE DETALIATE
        model.addAttribute("datoriiDetaliate", cheltuieliRepository.getDatoriiDetaliate(user.getIdUtilizator()));
        model.addAttribute("debitoriDetaliat", cheltuieliRepository.getDebitoriDetaliat(user.getIdUtilizator()));

        return "user_details";
    }

    // --- CHELTUIELI (ADD/EDIT/DELETE) ---
    @PostMapping("/cheltuieli/adauga")
    public String adaugaCheltuiala(@RequestParam("suma") Double suma,
                                   @RequestParam("descriere") String descriere,
                                   @RequestParam("categorie") Integer idCategorie,
                                   HttpSession session) {
        Utilizator user = (Utilizator) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/";

        cheltuieliRepository.adaugaCheltuialaNoua(
                user.getIdGrup(), user.getIdUtilizator(), idCategorie, suma, descriere, LocalDate.now()
        );

        Integer idCheltuialaNoua = cheltuieliRepository.getLastCheltuialaId();
        List<Utilizator> colegi = cheltuieliRepository.gasesteUseriDinGrup(user.getIdGrup());

        if (!colegi.isEmpty()) {
            Double cotaParte = suma / colegi.size();
            for (Utilizator coleg : colegi) {
                if (!coleg.getIdUtilizator().equals(user.getIdUtilizator())) {
                    cheltuieliRepository.adaugaParticipare(idCheltuialaNoua, coleg.getIdUtilizator(), cotaParte);
                }
            }
        }

        return "redirect:/details";
    }

    @GetMapping("/cheltuieli/delete/{id}")
    public String stergeCheltuiala(@PathVariable("id") Integer id, HttpSession session) {
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj == null) return "redirect:/";
        cheltuieliRepository.stergeCheltuiala(id);
        return "redirect:/details";
    }

    @GetMapping("/cheltuieli/edit/{id}")
    public String arataPaginaEditare(@PathVariable("id") Integer id, Model model, HttpSession session) {
        Object userObj = session.getAttribute("loggedInUser");
        if (userObj == null) return "redirect:/";
        Optional<Cheltuieli> cheltuialaOpt = cheltuieliRepository.gasesteDupaId(id);
        if (cheltuialaOpt.isPresent()) { model.addAttribute("cheltuiala", cheltuialaOpt.get()); return "edit_cheltuiala"; }
        return "redirect:/details";
    }

    @PostMapping("/cheltuieli/update")
    public String actualizeazaCheltuiala(@RequestParam("idCheltuiala") Integer id, @RequestParam("descriere") String descriere, @RequestParam("suma") Double suma, @RequestParam("categorie") Integer idCategorie) {
        cheltuieliRepository.actualizeazaCheltuiala(id, descriere, suma, idCategorie);
        return "redirect:/details";
    }

    // --- ADMIN ---
    @GetMapping("/admin")
    public String showAdminPage(HttpSession session, Model model) {
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) return "redirect:/";
        model.addAttribute("listaUtilizatoriComplexa", cheltuieliRepository.getUtilizatoriCuNumeGrup());
        model.addAttribute("listaGrupuri", grupRepository.findAll());
        return "admin_dashboard";
    }

    @GetMapping("/admin/stats")
    public String showStatistics(@RequestParam(value = "limitaDatorie", required = false, defaultValue = "50") Double limita, HttpSession session, Model model) {
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) return "redirect:/";
        model.addAttribute("statsGrupuri", cheltuieliRepository.getStatisticiGrupuri());
        model.addAttribute("statsUseri", cheltuieliRepository.getTopUtilizatori());
        model.addAttribute("istoricPlati", cheltuieliRepository.getIstoricPlati());
        model.addAttribute("useriPesteMedie", cheltuieliRepository.getUseriPesteMedie());
        model.addAttribute("grupuriPasive", cheltuieliRepository.getGrupuriFaraCheltuieli());
        model.addAttribute("maxPerCategorie", cheltuieliRepository.getMaxPerCategorie());
        model.addAttribute("datorniciMari", cheltuieliRepository.getUseriCuDatoriiMari(limita));
        model.addAttribute("limitaSelectata", limita);
        return "admin_stats";
    }

    // --- ADMIN GRUPURI/USERI ---
    @PostMapping("/admin/add-grup")
    public String adaugaGrup(@RequestParam("numeGrup") String nume, @RequestParam("descriere") String descriere, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        grupRepository.adaugaGrupNou(nume, descriere); return "redirect:/admin";
    }
    @GetMapping("/admin/delete-grup/{id}")
    public String stergeGrup(@PathVariable("id") Integer id, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        try { grupRepository.stergeGrup(id); } catch (Exception e) {} return "redirect:/admin";
    }
    @GetMapping("/admin/edit-grup/{id}")
    public String paginaEditGrup(@PathVariable("id") Integer id, Model model, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        Optional<Grup> g = grupRepository.gasesteGrupDupaId(id); if (g.isPresent()) { model.addAttribute("grup", g.get()); return "edit_grup_admin"; } return "redirect:/admin";
    }
    @PostMapping("/admin/update-grup")
    public String updateGrup(@RequestParam("idGrup") Integer id, @RequestParam("numeGrup") String nume, @RequestParam("descriere") String descriere, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        grupRepository.actualizeazaGrup(id, nume, descriere); return "redirect:/admin";
    }
    @PostMapping("/admin/add-user")
    public String adaugaUserAdmin(@RequestParam("nume") String nume, @RequestParam("email") String email, @RequestParam("telefon") String telefon, @RequestParam("idGrup") Integer idGrup, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        utilizatorRepository.adaugaUtilizatorNou(nume, email, telefon, idGrup); return "redirect:/admin";
    }
    @GetMapping("/admin/delete/{id}")
    public String stergeUtilizator(@PathVariable("id") Integer id, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        utilizatorRepository.stergeUtilizatorDupaId(id); return "redirect:/admin";
    }
    @GetMapping("/admin/edit-user/{id}")
    public String paginaEditUser(@PathVariable("id") Integer id, Model model, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        Optional<Utilizator> u = utilizatorRepository.gasesteDupaId(id); if (u.isPresent()) { model.addAttribute("utilizator", u.get()); model.addAttribute("listaGrupuri", grupRepository.findAll()); return "edit_user_admin"; } return "redirect:/admin";
    }
    @PostMapping("/admin/update-user")
    public String updateUser(@RequestParam("idUtilizator") Integer id, @RequestParam("nume") String nume, @RequestParam("email") String email, @RequestParam("telefon") String telefon, @RequestParam("idGrup") Integer idGrup, HttpSession session) {
        if (session.getAttribute("isAdmin") != Boolean.TRUE) return "redirect:/";
        utilizatorRepository.actualizeazaUtilizator(id, nume, email, telefon, idGrup); return "redirect:/admin";
    }
}