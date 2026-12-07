package pe.edu.senati.citas_terapista_web.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.senati.citas_terapista_web.dao.ClienteDao;
import pe.edu.senati.citas_terapista_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_terapista_web.dto.AntecedenteForm;
import pe.edu.senati.citas_terapista_web.dto.ResumenDTO;
import pe.edu.senati.citas_terapista_web.modelo.Cliente;

@Service
public class ClienteService {

    private final ClienteDao dao;

    public ClienteService(ClienteDao dao) {
        this.dao = dao;
    }

    public List<Cliente> listar(String dni) {
        return dao.listar(dni);
    }

    public Cliente buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente " + id));
    }

    public List<AntecedenteDTO> antecedentes(Long id) {
        buscar(id);
        return dao.antecedentes(id);
    }

    public AntecedenteDTO agregarAntecedente(Long id, AntecedenteForm form) {
        return dao.agregarAntecedente(id, form.aDTO())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente " + id));
    }

    public List<ResumenDTO> resumen() {
        return dao.resumen();
    }
}
