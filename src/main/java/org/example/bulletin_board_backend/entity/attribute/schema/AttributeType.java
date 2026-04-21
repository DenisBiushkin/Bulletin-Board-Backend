package org.example.bulletin_board_backend.entity.attribute.schema;

public enum AttributeType {
    TEXT,
    SELECT, // цвет: красный, желтый, зеленый либо
    //если multiselect=true то можно неск значений запихать
    RANGE, //от до    RAM:4G
    REFERENCE;//означает каскад для зависимостей

    public String getValue() {
        return this.name();
    }
}
//Imitating Braining...
//Text не являтся атрибутом для записи в Advertisement
//но является фильтрующим

//Range Конкретное значение число [""] Проверка: попадание в диапазон

//Select ["",""] Проверка: на Multiselect на сервере

/**  Что будем записывать в Advertisement
 * RequestAttributeValue
 *  attributeId: 3
 *  usingValuesIds true/false указывает на использование reference и их Id
 *  valueIds: [1,2,3]
 *  values:["","",""]
 * **/