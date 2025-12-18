package mk.ukim.finki.wp.kol2025g2.web;

import mk.ukim.finki.wp.kol2025g2.model.SkiResort;
import mk.ukim.finki.wp.kol2025g2.model.SkiSlope;
import mk.ukim.finki.wp.kol2025g2.model.SlopeDifficulty;
import mk.ukim.finki.wp.kol2025g2.service.SkiResortService;
import mk.ukim.finki.wp.kol2025g2.service.SkiSlopeService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequestMapping("/ski-slopes")
public class SkiSlopeController {

        /**
     * This method should use the "list.html" template to display all ski slopes.
     * The method should be mapped on paths '/' and '/ski-slopes'.
     * The arguments that this method takes are optional and can be 'null'.
     * The filtered ski slopes that are the result of the call
     * findPage method from the SkiSlopeService should be displayed.
     * If you want to return a paginated result, you should also pass the page number and the page size as arguments.
     *
     * @param name       Filters ski slopes whose names contain the specified text.
     * @param length     Filters ski slopes longer than the specified length in meters.
     * @param difficulty Filters ski slopes matching the specified difficulty level.
     * @param skiResort  Filters ski slopes belonging to the specified ski center.
     * @param pageNum    The page number
     * @param pageSize   The number of items per page
     * @return The view "list.html".
     */

    private final SkiSlopeService skiSlopeService;
    private final SkiResortService skiResortService;

    public SkiSlopeController(SkiSlopeService skiSlopeService, SkiResortService skiResortService) {
        this.skiSlopeService = skiSlopeService;
        this.skiResortService = skiResortService;
    }
    @GetMapping({"", "/"})
    public String listAll(@RequestParam(required = false) String name,
                          @RequestParam(required = false) Integer length,
                          @RequestParam(required = false) SlopeDifficulty difficulty,
                          @RequestParam(required = false) Long skiResort,
                          @RequestParam(defaultValue = "1") Integer pageNum, // МОРА ДА Е 1
                          @RequestParam(defaultValue = "20") Integer pageSize, // ТЕСТОТ БАРА 20
                          Model model) {

        // Тестот праќа 1 за прва страна, Spring бара 0.
        int pageIndex = (pageNum != null && pageNum > 0) ? pageNum - 1 : 0;

        Page<SkiSlope> page = skiSlopeService.findPage(name, length, difficulty, skiResort, pageIndex, pageSize);

        model.addAttribute("slopesPage", page);
        model.addAttribute("resorts", skiResortService.listAll());
        model.addAttribute("difficulties", SlopeDifficulty.values());

        // Врати ги овие за филтерот да остане пополнет (Selenium го проверува ова)
        model.addAttribute("name", name);
        model.addAttribute("length", length);
        model.addAttribute("difficulty", difficulty);
        model.addAttribute("skiResort", skiResort);

        return "list";
    }
    /**
     * This method should display the "form.html" template.
     * The method should be mapped on path '/ski-slopes/add'.
     *
     * @return The view "form.html".
     */
    @GetMapping("/add")
    public String showAdd(Model model) {
        model.addAttribute("resorts", skiResortService.listAll());
        model.addAttribute("difficulties", SlopeDifficulty.values());
        model.addAttribute("slope", new SkiSlope());
        return "form";
    }

    /**
     * This method should display the "form.html" template.
     * However, in this case, all 'input' elements should be filled with the appropriate value for the ski slope that is updated.
     * The method should be mapped on path '/ski-slopes/edit/[id]'.
     *
     * @return The view "form.html".
     */
    @GetMapping("/edit/{id}")
    public String showEdit(@PathVariable Long id, Model model) {
        SkiSlope slope = skiSlopeService.findById(id);
        model.addAttribute("slope", slope);
        model.addAttribute("resorts", skiResortService.listAll());
        model.addAttribute("difficulties", SlopeDifficulty.values());
        return "form";

    }

    /**
     * This method should create a ski slope given the arguments it takes.
     * The method should be mapped on path '/ski-slopes'.
     * After the ski slope is created, all ski slopes should be displayed.
     *
     * @return The view "list.html".
     */
    @PostMapping("")
    public String create(@RequestParam String name,
                         @RequestParam Integer length,
                         @RequestParam SlopeDifficulty difficulty,
                         @RequestParam Long skiResort) {

        skiSlopeService.create(name, length, difficulty, skiResort);
        return "redirect:/ski-slopes";
    }

    /**
     * This method should update a ski slope given the arguments it takes.
     * The method should be mapped on path '/ski-slopes/[id]'.
     * After the ski slope is updated, all ski slopes should be displayed.
     *
     * @return The view "list.html".
     */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String name,
                         @RequestParam Integer length,
                         @RequestParam SlopeDifficulty difficulty,
                         @RequestParam Long skiResort) {

        skiSlopeService.update(id, name, length, difficulty, skiResort);
        return "redirect:/ski-slopes";
    }

    /**
     * This method should delete the ski slope that has the appropriate identifier.
     * The method should be mapped on path '/ski-slopes/delete/[id]'.
     * After the ski slope is deleted, all ski slopes should be displayed.
     *
     * @return The view "list.html".
     */

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        skiSlopeService.delete(id);
        return "redirect:/ski-slopes";
    }

    /**
     * This method should close a ski slope.
     * The method should be mapped on path '/ski-slopes/close/[id]'.
     * After the selected ski slope is closed, all ski slopes should be displayed.
     *
     * @param id The ID of the ski slope to close.
     * @return The view "list.html".
     */

    @PostMapping("/close/{id}")
    public String close(@PathVariable Long id) {
        skiSlopeService.close(id);
        return "redirect:/ski-slopes";
    }
}