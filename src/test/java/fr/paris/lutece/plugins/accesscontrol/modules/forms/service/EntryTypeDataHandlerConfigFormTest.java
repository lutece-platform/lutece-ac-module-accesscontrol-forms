/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.accesscontrol.modules.forms.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.accesscontrol.modules.forms.business.EntryTypeDataHandlerConfig;
import fr.paris.lutece.plugins.accesscontrol.modules.forms.business.EntryTypeDataHandlerConfigHome;
import fr.paris.lutece.plugins.forms.business.Question;
import fr.paris.lutece.plugins.forms.business.QuestionHome;
import fr.paris.lutece.test.LuteceTestCase;

/**
 * Renders the configuration form of the data handler with the core FreeMarker configuration (HTML auto-escaping,
 * LUT-33153): the form is HTML, which plugin-accesscontrol marks as markup, and the question codes it lists are escaped.
 */
public class EntryTypeDataHandlerConfigFormTest extends LuteceTestCase
{
    private static final int ID_CONTROLLER = 9071;
    private static final String CODE = "code<b>\"x\"</b>";
    private static final String CODE_ESCAPED = "code&lt;b&gt;&quot;x&quot;&lt;/b&gt;";

    /**
     * The question codes are written as text, the configured one selected, inside the select element of the form.
     */
    @Test
    public void testQuestionCodesAreEscaped( )
    {
        Question question = new Question( );
        question.setCode( CODE );
        question.setTitle( "Question" );
        question.setColumnTitle( "Question" );
        QuestionHome.create( question );
        EntryTypeDataHandlerConfig config = new EntryTypeDataHandlerConfig( );
        config.setIdController( ID_CONTROLLER );
        config.setCodeQuestion( CODE );
        EntryTypeDataHandlerConfigHome.create( config );
        try
        {
            String strHtml = new EntryTypeDataHandler( ).getDataHandlerConfigForm( Locale.FRENCH, ID_CONTROLLER );

            assertTrue( strHtml.contains( "<select" ), strHtml );
            assertTrue( strHtml.contains( "name=\"code_question\"" ), strHtml );
            assertTrue( strHtml.contains( "value=\"" + CODE_ESCAPED + "\"" ), strHtml );
            assertTrue( strHtml.contains( "selected=\"selected\" title=\"" + CODE_ESCAPED + "\"" ), strHtml );
            assertTrue( strHtml.contains( ">" + CODE_ESCAPED + "</option>" ), strHtml );
            assertFalse( strHtml.contains( CODE ), strHtml );
        }
        finally
        {
            EntryTypeDataHandlerConfigHome.remove( ID_CONTROLLER );
            QuestionHome.remove( question.getId( ) );
        }
    }
}
