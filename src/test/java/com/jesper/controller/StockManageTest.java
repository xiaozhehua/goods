package com.jesper.controller;

import com.jesper.mapper.ItemCategoryMapper;
import com.jesper.mapper.ItemMapper;
import com.jesper.model.Item;
import com.jesper.model.ItemCategory;
import com.jesper.util.DateUtil;
import com.jesper.util.PageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.text.SimpleDateFormat;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class StockManageTest {

    @InjectMocks
    private StockManage stockManage;

    @Mock
    private ItemMapper itemMapper;

    @Mock
    private ItemCategoryMapper itemCategoryMapper;

    @Mock
    private Model model;

    private List<Item> itemList;
    private List<ItemCategory> itemCategoryList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化模拟数据 - 商品
        itemList = new ArrayList<>();
        Item item1 = new Item();
        item1.setId(1);
        item1.setTitle("iPhone 14");
        item1.setPrice(9999);
        item1.setNum(50);
        item1.setUpdated(new Date());
        item1.setCid(1);
        item1.setMinNum(10);
        item1.setMaxNum(100);
        item1.setCategoryName("手机");
        itemList.add(item1);

        Item item2 = new Item();
        item2.setId(2);
        item2.setTitle("MacBook Pro");
        item2.setPrice(19999);
        item2.setNum(20);
        item2.setUpdated(new Date());
        item2.setCid(2);
        item2.setMinNum(5);
        item2.setMaxNum(50);
        item2.setCategoryName("电脑");
        itemList.add(item2);

        // 初始化商品分类数据
        itemCategoryList = new ArrayList<>();
        ItemCategory category1 = new ItemCategory();
        category1.setId(1);
        category1.setName("手机");
        category1.setStatus(1);
        category1.setCreated(new Date());
        itemCategoryList.add(category1);

        ItemCategory category2 = new ItemCategory();
        category2.setId(2);
        category2.setName("电脑");
        category2.setStatus(1);
        category2.setCreated(new Date());
        itemCategoryList.add(category2);
    }

    @Test
    void testStockManage_ReturnsViewNameWithItemListAndCategories() {
        Item item = new Item();
        item.setTitle("iPhone 14");
        item.setCid(1);
        item.setMinNum(10);
        item.setMaxNum(100);

        when(itemMapper.count(any(Item.class))).thenReturn(itemList.size());
        when(itemMapper.listS(any(Item.class))).thenReturn(itemList);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(itemCategoryList);

        String view = stockManage.stockManage(item, 1, 0, 0, model);

        // 验证返回视图
        assertThat(view).isEqualTo("item/stockManage");

        // 验证是否添加了必要的属性到 model
        verify(model).addAttribute(eq("itemList"), anyList());
        verify(model).addAttribute(eq("itemCategoryList"), eq(itemCategoryList));
        verify(model).addAttribute(eq("item"), eq(item));
    }

    @Test
    void testStockManage_WhenPageSizeIsZero_ShouldUseDefaultPageSize() {
        Item item = new Item();

        when(itemMapper.count(any(Item.class))).thenReturn(itemList.size());
        when(itemMapper.listS(any(Item.class))).thenReturn(itemList);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(itemCategoryList);

        stockManage.stockManage(item, 1, 0, 0, model);

        // 使用 ArgumentCaptor 捕获 item 被传入时的状态
        verify(itemMapper).listS(argThat(argument -> {
            assertEquals(50, argument.getEnd());
            return true;
        }));
    }


    @Test
    void testStockManage_WithPagination_ShouldSetPageHTML() {
        Item item = new Item();
        item.setTitle("iPhone 14");

        when(itemMapper.count(any(Item.class))).thenReturn(itemList.size());
        when(itemMapper.listS(any(Item.class))).thenReturn(itemList);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(itemCategoryList);

        stockManage.stockManage(item, 1, 20, 0, model);

        // 验证分页 HTML 是否正确生成
        verify(model).addAttribute(eq("pageHTML"), anyString());
    }

    @Test
    void testStockManage_WithEmptyItemCategoryList_ShouldStillProceed() {
        Item item = new Item();
        when(itemMapper.count(any(Item.class))).thenReturn(itemList.size());
        when(itemMapper.listS(any(Item.class))).thenReturn(itemList);
        when(itemCategoryMapper.list(any(ItemCategory.class))).thenReturn(Collections.emptyList());

        String view = stockManage.stockManage(item, 1, 20, 0, model);

        assertThat(view).isEqualTo("item/stockManage");
        verify(model).addAttribute(eq("itemCategoryList"), eq(Collections.emptyList()));
    }
}
