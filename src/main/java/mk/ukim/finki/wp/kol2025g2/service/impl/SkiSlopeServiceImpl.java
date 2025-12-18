package mk.ukim.finki.wp.kol2025g2.service.impl;

import mk.ukim.finki.wp.kol2025g2.model.SkiResort;
import mk.ukim.finki.wp.kol2025g2.model.SkiSlope;
import mk.ukim.finki.wp.kol2025g2.model.SlopeDifficulty;
import mk.ukim.finki.wp.kol2025g2.model.exceptions.InvalidSkiSlopeIdException;
import mk.ukim.finki.wp.kol2025g2.repository.SkiResortRepository;
import mk.ukim.finki.wp.kol2025g2.repository.SkiSlopeRepository;
import mk.ukim.finki.wp.kol2025g2.service.SkiSlopeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SkiSlopeServiceImpl implements SkiSlopeService {

    private final SkiSlopeRepository skiSlopeRepository;
    private final SkiResortRepository skiResortRepository;

    public SkiSlopeServiceImpl(SkiSlopeRepository skiSlopeRepository, SkiResortRepository skiResortRepository) {
        this.skiSlopeRepository = skiSlopeRepository;
        this.skiResortRepository = skiResortRepository;
    }

    @Override
    public List<SkiSlope> listAll() {
        return skiSlopeRepository.findAll();
    }

    @Override
    public SkiSlope findById(Long id) {
        return skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
    }

    @Override
    public SkiSlope create(String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if (name == null || name.isEmpty() || length == null) {
            throw new IllegalArgumentException();
        }

        SkiResort resort = skiResortRepository.findById(skiResort)
                .orElseThrow(IllegalArgumentException::new);

        SkiSlope slope = new SkiSlope(name, length, difficulty, resort, false);
        return skiSlopeRepository.save(slope);
    }

    @Override
    public SkiSlope update(Long id, String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        SkiSlope slope = findById(id);

        if (name != null && !name.isEmpty()) slope.setName(name);
        if (length != null) slope.setLength(length);
        if (difficulty != null) slope.setDifficulty(difficulty);
        if (skiResort != null) {
            SkiResort resort = skiResortRepository.findById(skiResort)
                    .orElseThrow(IllegalArgumentException::new);
            slope.setSkiResort(resort);
        }

        return skiSlopeRepository.save(slope);
    }

    @Override
    public SkiSlope delete(Long id) {
        SkiSlope slope = findById(id);
        skiSlopeRepository.delete(slope);
        return slope;
    }

    @Override
    public SkiSlope close(Long id) {
        SkiSlope slope = findById(id);
        if (!slope.isClosed()) {
            slope.setClosed(true);
            skiSlopeRepository.save(slope);
        }
        return slope;
    }

    @Override
    public Page<SkiSlope> findPage(String name, Integer length, SlopeDifficulty difficulty, Long skiResortId, int pageNum, int pageSize) {
        // Користи Specification за динамичко пребарување
        Specification<SkiSlope> spec = Specification.where(null);

        if (name != null && !name.isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.like(root.get("name"), "%" + name + "%"));
        }
        if (length != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("length"), length));
        }
        if (difficulty != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("difficulty"), difficulty));
        }
        if (skiResortId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("skiResort").get("id"), skiResortId));
        }

        // Мора да врати Page објект за пагинацијата да работи
        return this.skiSlopeRepository.findAll(spec, PageRequest.of(pageNum, pageSize));
    }

}
