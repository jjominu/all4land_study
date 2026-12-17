package map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class MapController {
    @RequestMapping(value = "/oceanmap.do", method = RequestMethod.GET)
    public ModelAndView oceanmap() {
        ModelAndView map = new ModelAndView("map/map");
        map.addObject("vworldKey", System.getenv("VWORLD_KEY"));
        map.addObject("safeMapKey", System.getenv("SAFEMAP_KEY"));
        return map;
    }
}
