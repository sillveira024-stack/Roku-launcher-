sub init()
    m.selected = 1
    m.tileIds = ["tile1", "tile2", "tile3", "tile4", "tile5"]
    m.accentIds = ["accent1", "accent2", "accent3", "accent4", "accent5"]
    m.names = ["YouTube", "Netflix", "Prime Video", "Disney+", "Configurações"]
    m.descriptions = [
        "Aplicativo de vídeos e entretenimento.",
        "Filmes e séries da Netflix.",
        "Filmes e séries do Prime Video.",
        "Filmes, séries e conteúdos Disney.",
        "Informações e opções do Roku Glass."
    ]
    m.top.setFocus(true)
    updateSelection()
end sub

sub updateSelection()
    for i = 0 to 4
        tile = m.top.findNode(m.tileIds[i])
        accent = m.top.findNode(m.accentIds[i])
        if i = m.selected - 1
            tile.color = "#26395C"
            accent.color = "#A78BFA"
            accent.height = 10
        else
            tile.color = "#121E32"
            accent.color = "#52617A"
            accent.height = 5
        end if
    end for
    m.top.findNode("infoTitle").text = m.names[m.selected - 1]
    m.top.findNode("infoHint").text = m.descriptions[m.selected - 1] + "   •   Setas para navegar   •   OK para selecionar"
end sub

function onKeyEvent(key as String, press as Boolean) as Boolean
    if not press then return false
    oldSelection = m.selected

    if key = "right" then
        if m.selected < 5 then m.selected = m.selected + 1
    else if key = "left" then
        if m.selected > 1 then m.selected = m.selected - 1
    else if key = "OK" then
        if m.selected = 5 then
            m.top.findNode("infoHint").text = "Configurações: esta área ainda está em desenvolvimento."
        else
            m.top.findNode("infoHint").text = m.names[m.selected - 1] + " • Para abrir o serviço, é necessário integrar o ID do canal instalado."
        end if
        return true
    else
        return false
    end if

    if oldSelection <> m.selected then updateSelection()
    return true
end function
