package org.example.bulletin_board_backend.entity.attribute.response;
//TODO разделить внутренний и внешний конфиг атрибутов
public enum AttributeTypeSchema {

        /** Текстовое поле (описание, заголовок, VIN и т.д.) */
        TEXT,//100%

        /** Число (объём двигателя, память, пробег без диапазона) */
        NUMERIC,//хз хз не увидел

        /** Диапазон чисел (цена, год, пробег, площадь) */
        RANGE,//100%


        /** что то одно из списка  */
        ENUM,//select

        /** ENUM_MULTI — выбор нескольких значений (комплектация) */

        /** REFERENCE — справочник (бренд, модель) */
        REFERENCE,

        /** REFERENCE_MULTI — справочник с множественным выбором */
        REFERENCE_MULTI, //мб просто обойтись

    }