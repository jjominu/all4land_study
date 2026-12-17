package test;

import board.vo.CriteriaVO;
import common.PageUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageUtilTest {
    private PageUtil pages(int number, int count) {
        CriteriaVO criteria = new CriteriaVO();
        criteria.setPage(number);
        PageUtil pages = new PageUtil();
        pages.setCri(criteria);
        pages.setTotalCount(count);
        return pages;
    }

    @Test
    void emptyListStartsAtZeroOffset() {
        PageUtil empty = pages(0, 0);
        assertEquals(0, empty.getCri().getPageStart());
        assertFalse(empty.isPrev());
        assertFalse(empty.isNext());
    }

    @Test
    void nextGroupExistsOnlyWhenAnotherRowExists() {
        assertFalse(pages(10, 100).isNext());
        assertTrue(pages(10, 101).isNext());
        PageUtil last = pages(11, 101);
        assertEquals(100, last.getCri().getPageStart());
        assertEquals(11, last.getStartPage());
        assertEquals(11, last.getEndPage());
        assertTrue(last.isPrev());
        assertFalse(last.isNext());
    }
}
