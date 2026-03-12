package com.jesper.controller;

import com.jesper.mapper.ItemMapper;
import com.jesper.mapper.ReItemMapper;
import com.jesper.model.Item;
import com.jesper.model.ReItem;
import com.jesper.model.ResObject;
import com.jesper.util.DateUtil;
import com.jesper.util.PageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ReItemControllerTest {

    @InjectMocks
    private ReItemController reItemController;

    @Mock
    private ReItemMapper reItemMapper;

    @Mock
    private ItemMapper itemMapper;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    private List<ReItem> reItemList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化模拟数据
        reItemList = new ArrayList<>();
        ReItem reItem1 = new ReItem();
        reItem1.setId(1001);
        reItem1.setTitle("Recovered iPhone");
        reItem1.setPrice(9999);
        reItem1.setCid(1);
        reItem1.setNum(10);
        reItem1.setStatus(3); // 已删除状态
        reItem1.setSellPoint("高端旗舰手机");
        reItem1.setImage("iphone14.jpg");
        reItem1.setBarcode("1234567890123");
        reItem1.setRecovered(new Date());
        reItemList.add(reItem1);
    }

    @Test
    void testRecoverManage_ListsReItems_ReturnsViewName() {
        when(reItemMapper.selectAll()).thenReturn(reItemList);

        ReItem reItem = new ReItem();
        String view = reItemController.itemManage(reItem, 1, 50, 0, model);
        assertThat(view).isEqualTo("item/recoverManage");

        verify(model).addAttribute(eq("reItemList"), anyList());
    }

    @Test
    void testRecoverManage_WithPagination_ShouldSetPageHTML() {
        when(reItemMapper.selectAll()).thenReturn(reItemList);

        ReItem reItem = new ReItem();
        String view = reItemController.itemManage(reItem, 1, 20, 0, model);
        verify(model).addAttribute(eq("pageHTML"), anyString());
    }

    @Test
    void testReItemEditState_RestoreItemToNormal() {
        ReItem reItem = new ReItem();
        reItem.setId(1001);

        ReItem reItemFromDB = new ReItem();
        reItemFromDB.setId(1001);
        reItemFromDB.setTitle("Recovered iPhone");
        reItemFromDB.setPrice(9999);
        reItemFromDB.setCid(1);
        reItemFromDB.setNum(10);
        reItemFromDB.setStatus(3);
        reItemFromDB.setSellPoint("高端旗舰手机");
        reItemFromDB.setImage("iphone14.jpg");
        reItemFromDB.setBarcode("1234567890123");

        when(reItemMapper.selectByPrimaryKey(1001)).thenReturn(reItemFromDB);

        ResObject<Object> response = reItemController.reItemEditState(reItem);

        // 验证插入到 item 表和删除回收站记录
        verify(itemMapper).insert(any(Item.class));
        verify(reItemMapper).deleteByPrimaryKey(1001);

        assertThat(response.getResCode()).isEqualTo("01");
        assertThat(response.getResMessage()).isEqualTo("请求成功");
    }

    @Test
    void testDeleteItemEditState_RemoveFromRecycleBin() {
        ReItem reItem = new ReItem();
        reItem.setId(1001);

        reItemController.deleteItemEditState(reItem);

        verify(reItemMapper).deleteByPrimaryKey(1001);
    }
}
