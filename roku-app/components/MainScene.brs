sub init()
    m.selected = 1
    m.tileIds = ["tile1", "tile2", "tile3", "tile4", "tile5"]
    m.innerIds = ["tile1inner", "tile2inner", "tile3inner", "tile4inner", "tile5inner"]
    m.names = ["YouTube", "Netflix", "Prime Video", "Disney+", "Configurações"]
    m.descriptions = [
        "Atalho de entretenimento YouTube",
        "Atalho de entretenimento Netflix",
        "Atalho de entretenimento Prime Video",
        "Atalho de entretenimento Disney+",
        "Preferências e informações do Roku Glass"
    ]
    m.top.setFocus(true)
    updateSelection()
end sub

sub updateSelection()
    for i = 0 to 4
        tile = m.top.findNode(m.tileIds[i])
        inner = m.top.findNode(m.innerIds[i])
        if i = m.selected - 1
            tile.color = "#6941C6"
            tile.opacity = 1.0
            inner.color = "#4779C8"
            inner.opacity = 0.9
        else
            tile.color = "#17243B"
            tile.opacity = 0.92
            inner.color = "#263C5D"
            inner.opacity = 0.62
        end if
    end for

    title = m.top.findNode("infoTitle")
    hint = m.top.findNode("infoHint")
    title.text = m.names[m.selected - 1] + " selecionado"
    hint.text = m.descriptions[m.selected - 1] + " • OK para selecionar"
end sub

function onKeyEvent(key as String, press as Boolean) as Boolean
    if not press then return false

    oldSelection = m.selected

    if key = "right" then
        if m.selected = 1 then
            m.selected = 2
        else if m.selected = 2 then
            m.selected = 3
        else if m.selected = 4 then
            m.selected = 5
        end if
    else if key = "left" then
        if m.selected = 3 then
            m.selected = 2
        else if m.selected = 2 then
            m.selected = 1
        else if m.selected = 5 then
            m.selected = 4
        end if
    else if key = "down" then
        if m.selected <= 3 then
            if m.selected = 1 then
                m.selected = 4
            else
                m.selected = 5
            end if
        end if
    else if key = "up" then
        if m.selected = 4 then
            m.selected = 1
        else if m.selected = 5 then
            m.selected = 2
        end if
    else if key = "OK" then
        if m.selected = 5 then
            m.top.findNode("infoHint").text = "Configurações do Roku Glass: versão de demonstração."
        else
            m.top.findNode("infoHint").text = "Atalho " + m.names[m.selected - 1] + " selecionado. A abertura direta depende do ID do canal instalado."
        end if
        return true
    else
        return false
    end if

    if oldSelection <> m.selected then updateSelection()
    return true
end function
